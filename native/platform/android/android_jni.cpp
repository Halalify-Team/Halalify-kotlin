#include <android/asset_manager_jni.h>
#include <jni.h>

#include <cstdint>
#include <string>
#include <vector>

#include "asset_model_loader.h"
#include "halalify_audio.h"
#include "halalify_site_filter.h"
#include "halalify_vision.h"

namespace {

constexpr int kDetectionFields = 8;
void Throw(JNIEnv* env, const char* class_name, const std::string& message) {
    jclass exception_class = env->FindClass(class_name);
    if (exception_class != nullptr) env->ThrowNew(exception_class, message.c_str());
}

hb_engine* FromHandle(jlong handle) {
    return reinterpret_cast<hb_engine*>(static_cast<intptr_t>(handle));
}

hb_site_filter* SiteFilterFromHandle(jlong handle) {
    return reinterpret_cast<hb_site_filter*>(static_cast<intptr_t>(handle));
}

jlong ToSiteFilterHandle(hb_site_filter* filter) {
    return static_cast<jlong>(reinterpret_cast<intptr_t>(filter));
}

jlong ToHandle(hb_engine* engine) {
    return static_cast<jlong>(reinterpret_cast<intptr_t>(engine));
}

ha_audio_engine* AudioFromHandle(jlong handle) {
    return reinterpret_cast<ha_audio_engine*>(static_cast<intptr_t>(handle));
}

jlong ToAudioHandle(ha_audio_engine* engine) {
    return static_cast<jlong>(reinterpret_cast<intptr_t>(engine));
}

}  // namespace

extern "C" JNIEXPORT jlong JNICALL
Java_com_halalify_kotlin_network_NativeSiteFilterEngine_nativeCreate(
        JNIEnv* env,
        jobject /* instance */,
        jbyteArray java_blocklist) {
    if (java_blocklist == nullptr) {
        Throw(env, "java/lang/IllegalArgumentException", "Site blocklist bytes are required.");
        return 0;
    }
    const jsize size = env->GetArrayLength(java_blocklist);
    jbyte* bytes = env->GetByteArrayElements(java_blocklist, nullptr);
    if (bytes == nullptr) return 0;
    const char* error = nullptr;
    hb_site_filter* filter = hb_site_filter_create_from_buffer(
            reinterpret_cast<const uint8_t*>(bytes), static_cast<size_t>(size), &error);
    env->ReleaseByteArrayElements(java_blocklist, bytes, JNI_ABORT);
    if (filter == nullptr) {
        Throw(
                env,
                "java/lang/IllegalStateException",
                error == nullptr ? "Could not load the site blocklist." : error);
        return 0;
    }
    return ToSiteFilterHandle(filter);
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_halalify_kotlin_network_NativeSiteFilterEngine_nativeIsBlocked(
        JNIEnv* env,
        jobject /* instance */,
        jlong handle,
        jstring java_domain) {
    hb_site_filter* filter = SiteFilterFromHandle(handle);
    if (filter == nullptr || java_domain == nullptr) {
        Throw(env, "java/lang/IllegalArgumentException", "Site filter handle or domain is invalid.");
        return JNI_FALSE;
    }
    const char* domain = env->GetStringUTFChars(java_domain, nullptr);
    if (domain == nullptr) return JNI_FALSE;
    const bool blocked = hb_site_filter_is_blocked(filter, domain) != 0;
    env->ReleaseStringUTFChars(java_domain, domain);
    return blocked ? JNI_TRUE : JNI_FALSE;
}

extern "C" JNIEXPORT void JNICALL
Java_com_halalify_kotlin_network_NativeSiteFilterEngine_nativeDestroy(
        JNIEnv* /* env */,
        jobject /* instance */,
        jlong handle) {
    hb_site_filter_destroy(SiteFilterFromHandle(handle));
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_halalify_kotlin_model_NativeVisionEngine_nativeCreate(
        JNIEnv* env,
        jobject /* instance */,
        jobject java_asset_manager,
        jstring java_asset_name,
        jstring java_nsfw_asset_name,
        jint target) {
    if (java_asset_manager == nullptr || java_asset_name == nullptr ||
        java_nsfw_asset_name == nullptr) {
        Throw(env, "java/lang/IllegalArgumentException", "Asset manager and both model names are required.");
        return 0;
    }
    AAssetManager* asset_manager = AAssetManager_fromJava(env, java_asset_manager);
    const char* gender_asset_name = env->GetStringUTFChars(java_asset_name, nullptr);
    if (gender_asset_name == nullptr) return 0;
    const char* nsfw_asset_name = env->GetStringUTFChars(java_nsfw_asset_name, nullptr);
    if (nsfw_asset_name == nullptr) {
        env->ReleaseStringUTFChars(java_asset_name, gender_asset_name);
        return 0;
    }
    hb_config config = hb_default_config();
    config.target = target == 1 ? HB_BLUR_TARGET_MALE : HB_BLUR_TARGET_FEMALE;
    std::vector<uint8_t> gender_model_bytes;
    std::vector<uint8_t> nsfw_model_bytes;
    std::string error;
    const bool gender_loaded = halalify::android::ReadAsset(
            asset_manager, gender_asset_name, &gender_model_bytes, &error);
    if (gender_loaded && config.max_nsfw_regions > 0) {
        const bool nsfw_loaded = halalify::android::ReadAsset(
                asset_manager, nsfw_asset_name, &nsfw_model_bytes, &error);
        if (!nsfw_loaded) {
            env->ReleaseStringUTFChars(java_asset_name, gender_asset_name);
            env->ReleaseStringUTFChars(java_nsfw_asset_name, nsfw_asset_name);
            Throw(env, "java/lang/IllegalStateException", error);
            return 0;
        }
    }
    env->ReleaseStringUTFChars(java_asset_name, gender_asset_name);
    env->ReleaseStringUTFChars(java_nsfw_asset_name, nsfw_asset_name);
    if (!gender_loaded) {
        Throw(env, "java/lang/IllegalStateException", error);
        return 0;
    }

    hb_engine* engine = nullptr;
    // The real-time configuration does not use NSFW annotations. Avoid loading
    // that interpreter and its tensor arena on memory-constrained phones.
    const hb_status status = config.max_nsfw_regions == 0
        ? hb_engine_create_from_buffer(gender_model_bytes.data(), gender_model_bytes.size(), &config, &engine)
        : hb_engine_create_from_buffers(
            gender_model_bytes.data(),
            gender_model_bytes.size(),
            nsfw_model_bytes.data(),
            nsfw_model_bytes.size(),
            &config,
            &engine);
    if (status != HB_STATUS_OK || engine == nullptr) {
        const std::string model_error = engine == nullptr
                ? "LiteRT could not initialize the Halalify model."
                : hb_engine_last_error(engine);
        hb_engine_destroy(engine);
        Throw(env, "java/lang/IllegalStateException", model_error);
        return 0;
    }
    return ToHandle(engine);
}

extern "C" JNIEXPORT jfloatArray JNICALL
Java_com_halalify_kotlin_model_NativeVisionEngine_nativeProcess(
        JNIEnv* env,
        jobject /* instance */,
        jlong handle,
        jobject rgba_buffer,
        jint width,
        jint height,
        jint row_stride,
        jint rotation_degrees,
        jlong timestamp_ns) {
    hb_engine* engine = FromHandle(handle);
    uint8_t* pixels = static_cast<uint8_t*>(env->GetDirectBufferAddress(rgba_buffer));
    const jlong capacity = env->GetDirectBufferCapacity(rgba_buffer);
    const jlong required_bytes = static_cast<jlong>(row_stride) * height;
    if (engine == nullptr || pixels == nullptr || width <= 0 || height <= 0 ||
        row_stride < width * 4 || capacity < required_bytes) {
        Throw(env, "java/lang/IllegalArgumentException", "RGBA frame buffer is invalid.");
        return nullptr;
    }

    hb_frame frame{};
    frame.data = pixels;
    frame.width = width;
    frame.height = height;
    frame.row_stride = row_stride;
    frame.rotation_degrees = rotation_degrees;
    frame.timestamp_ns = timestamp_ns;
    frame.pixel_format = HB_PIXEL_FORMAT_RGBA8888;
    std::vector<hb_detection> detections(100);
    size_t detection_count = 0;
    const hb_status status = hb_engine_process(
            engine, &frame, detections.data(), detections.size(), &detection_count);
    if (status != HB_STATUS_OK) {
        Throw(env, "java/lang/IllegalStateException", hb_engine_last_error(engine));
        return nullptr;
    }

    jfloatArray result = env->NewFloatArray(
            static_cast<jsize>(detection_count * kDetectionFields));
    if (result == nullptr || detection_count == 0) return result;
    std::vector<float> flattened(detection_count * kDetectionFields);
    for (size_t index = 0; index < detection_count; ++index) {
        const hb_detection& detection = detections[index];
        const size_t base = index * kDetectionFields;
        flattened[base] = detection.x1;
        flattened[base + 1] = detection.y1;
        flattened[base + 2] = detection.x2;
        flattened[base + 3] = detection.y2;
        flattened[base + 4] = detection.confidence;
        flattened[base + 5] = static_cast<float>(detection.class_id);
        flattened[base + 6] = detection.should_blur ? 1.0F : 0.0F;
        flattened[base + 7] = detection.is_nsfw ? 1.0F : 0.0F;
    }
    env->SetFloatArrayRegion(
            result, 0, static_cast<jsize>(flattened.size()), flattened.data());
    return result;
}

extern "C" JNIEXPORT void JNICALL
Java_com_halalify_kotlin_model_NativeVisionEngine_nativeRestartAnalysisCycle(
        JNIEnv* env,
        jobject /* instance */,
        jlong handle) {
    hb_engine* engine = FromHandle(handle);
    if (engine == nullptr) {
        Throw(env, "java/lang/IllegalStateException", "Vision engine is closed.");
        return;
    }
    if (hb_engine_restart_analysis_cycle(engine) != HB_STATUS_OK) {
        Throw(env, "java/lang/IllegalStateException", hb_engine_last_error(engine));
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_halalify_kotlin_model_NativeVisionEngine_nativeUpdateTarget(
        JNIEnv* env,
        jobject /* instance */,
        jlong handle,
        jint target) {
    hb_engine* engine = FromHandle(handle);
    if (engine == nullptr) {
        Throw(env, "java/lang/IllegalStateException", "Vision engine is closed.");
        return;
    }
    hb_config config = hb_default_config();
    config.target = target == 1 ? HB_BLUR_TARGET_MALE : HB_BLUR_TARGET_FEMALE;
    if (hb_engine_update_config(engine, &config) != HB_STATUS_OK) {
        Throw(env, "java/lang/IllegalArgumentException", hb_engine_last_error(engine));
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_halalify_kotlin_model_NativeVisionEngine_nativeDestroy(
        JNIEnv* /* env */,
        jobject /* instance */,
        jlong handle) {
    hb_engine_destroy(FromHandle(handle));
}

extern "C" JNIEXPORT jlong JNICALL
Java_com_halalify_kotlin_audio_NativeMusicIsolationEngine_nativeCreate(
        JNIEnv* env,
        jobject /* instance */,
        jobject java_asset_manager,
        jstring java_asset_name,
        jint sample_rate,
        jint frame_samples,
        jfloat music_threshold) {
    if (java_asset_manager == nullptr || java_asset_name == nullptr) {
        Throw(env, "java/lang/IllegalArgumentException", "Audio asset manager and model name are required.");
        return 0;
    }
    AAssetManager* asset_manager = AAssetManager_fromJava(env, java_asset_manager);
    const char* asset_name = env->GetStringUTFChars(java_asset_name, nullptr);
    if (asset_name == nullptr) return 0;
    std::vector<uint8_t> model_bytes;
    std::string error;
    const bool loaded = halalify::android::ReadAsset(
            asset_manager, asset_name, &model_bytes, &error);
    env->ReleaseStringUTFChars(java_asset_name, asset_name);
    if (!loaded) {
        Throw(env, "java/lang/IllegalStateException", error);
        return 0;
    }

    ha_audio_config config = ha_audio_default_config();
    config.sample_rate = sample_rate;
    config.frame_samples = frame_samples;
    config.music_threshold = music_threshold;
    ha_audio_engine* engine = nullptr;
    const ha_status status = ha_audio_engine_create_from_buffer(
            model_bytes.data(), model_bytes.size(), &config, &engine);
    if (status != HA_STATUS_OK || engine == nullptr) {
        ha_audio_engine_destroy(engine);
        Throw(
                env,
                "java/lang/IllegalStateException",
                "LiteRT could not initialize the speech-only audio model; verify its tensor contract.");
        return 0;
    }
    return ToAudioHandle(engine);
}

extern "C" JNIEXPORT jfloat JNICALL
Java_com_halalify_kotlin_audio_NativeMusicIsolationEngine_nativeProcess(
        JNIEnv* env,
        jobject /* instance */,
        jlong handle,
        jshortArray java_input_pcm,
        jshortArray java_speech_pcm) {
    ha_audio_engine* engine = AudioFromHandle(handle);
    if (engine == nullptr || java_input_pcm == nullptr || java_speech_pcm == nullptr) {
        Throw(env, "java/lang/IllegalArgumentException", "Audio engine or PCM buffers are invalid.");
        return 0.0F;
    }
    const jsize input_samples = env->GetArrayLength(java_input_pcm);
    const jsize output_samples = env->GetArrayLength(java_speech_pcm);
    if (input_samples <= 0 || output_samples < input_samples) {
        Throw(env, "java/lang/IllegalArgumentException", "Speech PCM output is smaller than the input.");
        return 0.0F;
    }
    std::vector<int16_t> input(static_cast<size_t>(input_samples));
    std::vector<int16_t> speech(static_cast<size_t>(output_samples));
    env->GetShortArrayRegion(
            java_input_pcm, 0, input_samples, reinterpret_cast<jshort*>(input.data()));
    if (env->ExceptionCheck()) return 0.0F;
    ha_audio_result result{};
    const ha_status status = ha_audio_engine_process(
            engine,
            input.data(),
            input.size(),
            speech.data(),
            speech.size(),
            &result);
    if (status != HA_STATUS_OK) {
        Throw(env, "java/lang/IllegalStateException", ha_audio_engine_last_error(engine));
        return 0.0F;
    }
    env->SetShortArrayRegion(
            java_speech_pcm, 0, input_samples, reinterpret_cast<const jshort*>(speech.data()));
    return result.music_score;
}

extern "C" JNIEXPORT void JNICALL
Java_com_halalify_kotlin_audio_NativeMusicIsolationEngine_nativeDestroy(
        JNIEnv* /* env */,
        jobject /* instance */,
        jlong handle) {
    ha_audio_engine_destroy(AudioFromHandle(handle));
}
