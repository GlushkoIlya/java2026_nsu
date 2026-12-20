#include <jni.h>
#include <stdint.h>
#include <stdlib.h>
#include "ru_nsu_glushko_lab04_NativeMatrix.h"

JNIEXPORT jdoubleArray JNICALL Java_ru_nsu_glushko_lab04_NativeMatrix_multiply
  (JNIEnv *env, jclass cls, jdoubleArray left, jdoubleArray right, jint n) {
    (void)cls;
    if (left == NULL || right == NULL || n <= 0) return NULL;
    jlong cells = (jlong)n * (jlong)n;
    if (cells > INT32_MAX || (*env)->GetArrayLength(env, left) != cells ||
        (*env)->GetArrayLength(env, right) != cells) return NULL;

    jdouble *a = (*env)->GetDoubleArrayElements(env, left, NULL);
    if (a == NULL) return NULL;
    jdouble *b = (*env)->GetDoubleArrayElements(env, right, NULL);
    if (b == NULL) {
        (*env)->ReleaseDoubleArrayElements(env, left, a, JNI_ABORT);
        return NULL;
    }

    jdouble *result = calloc((size_t)cells, sizeof(*result));
    if (result == NULL) {
        (*env)->ReleaseDoubleArrayElements(env, left, a, JNI_ABORT);
        (*env)->ReleaseDoubleArrayElements(env, right, b, JNI_ABORT);
        return NULL;
    }

    for (jint i = 0; i < n; ++i) {
        for (jint k = 0; k < n; ++k) {
            const jdouble factor = a[(jlong)i * n + k];
            for (jint j = 0; j < n; ++j)
                result[(jlong)i * n + j] += factor * b[(jlong)k * n + j];
        }
    }

    jdoubleArray output = (*env)->NewDoubleArray(env, (jsize)cells);
    if (output != NULL)
        (*env)->SetDoubleArrayRegion(env, output, 0, (jsize)cells, result);

    free(result);
    (*env)->ReleaseDoubleArrayElements(env, left, a, JNI_ABORT);
    (*env)->ReleaseDoubleArrayElements(env, right, b, JNI_ABORT);
    return output;
}
