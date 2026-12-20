#include <jni.h>
#include <stdlib.h>
#include <stdint.h>
#include "ru_nsu_glushko_lab03_NativeOps.h"

typedef struct { jlong value; } NativeBox;

JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_allocate1Kb
  (JNIEnv *env, jclass cls) {
    (void)env; (void)cls;
    void *memory = calloc(1, 1024);
    return (jlong)(intptr_t)memory;
}

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_freeMemory
  (JNIEnv *env, jclass cls, jlong address) {
    (void)env; (void)cls;
    free((void *)(intptr_t)address);
}

JNIEXPORT jint JNICALL Java_ru_nsu_glushko_lab03_NativeOps_stringLength
  (JNIEnv *env, jclass cls, jstring value) {
    (void)cls;
    return value == NULL ? 0 : (*env)->GetStringLength(env, value);
}

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_updateBean
  (JNIEnv *env, jclass cls, jobject bean, jint number) {
    (void)cls;
    if (bean == NULL) return;
    jclass type = (*env)->GetObjectClass(env, bean);
    if (type == NULL) return;
    jfieldID field = (*env)->GetFieldID(env, type, "number", "I");
    if (field != NULL) (*env)->SetIntField(env, bean, field, number);
    (*env)->DeleteLocalRef(env, type);
}

JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_createBox
  (JNIEnv *env, jclass cls, jlong value) {
    (void)env; (void)cls;
    NativeBox *box = malloc(sizeof(*box));
    if (box == NULL) return 0;
    box->value = value;
    return (jlong)(intptr_t)box;
}

JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_readBox
  (JNIEnv *env, jclass cls, jlong address) {
    (void)env; (void)cls;
    NativeBox *box = (NativeBox *)(intptr_t)address;
    return box == NULL ? 0 : box->value;
}

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_freeBox
  (JNIEnv *env, jclass cls, jlong address) {
    (void)env; (void)cls;
    free((void *)(intptr_t)address);
}

JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_dangerousAllocate
  (JNIEnv *env, jclass cls) {
    (void)env; (void)cls;
    for (;;) {
        void *memory = malloc(1024 * 1024);
        if (memory == NULL) return;
        /* Intentionally leaked for the OOM demonstration only. */
        ((volatile unsigned char *)memory)[0] = 1;
    }
}
