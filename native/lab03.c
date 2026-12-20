#include <jni.h>
#include <stdlib.h>
#include <string.h>
#include <stdio.h>
#include <stdint.h>
#include "ru_nsu_glushko_lab03_NativeOps.h"
typedef struct { long value; } NativeBox;
JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_allocate1Kb(JNIEnv*e,jclass c){(void)e;(void)c;void*p=calloc(1,1024);return (jlong)(intptr_t)p;}
JNIEXPORT jstring JNICALL Java_ru_nsu_glushko_lab03_NativeOps_stringLength(JNIEnv*e,jclass c,jstring s){(void)c;if(!s)return (*e)->NewStringUTF(e,"0");const char*p=(*e)->GetStringUTFChars(e,s,NULL);if(!p)return NULL;char b[32];snprintf(b,sizeof b,"%zu",strlen(p));(*e)->ReleaseStringUTFChars(e,s,p);return (*e)->NewStringUTF(e,b);}
JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_updateBean(JNIEnv*e,jclass c,jobject o,jint v){(void)c;jclass k=(*e)->GetObjectClass(e,o);jfieldID f=(*e)->GetFieldID(e,k,"number","I");if(f)(*e)->SetIntField(e,o,f,v);}
JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_createBox(JNIEnv*e,jclass c,jlong v){(void)e;(void)c;NativeBox*b=malloc(sizeof *b);if(!b)return 0;b->value=v;return (jlong)(intptr_t)b;}
JNIEXPORT jlong JNICALL Java_ru_nsu_glushko_lab03_NativeOps_readBox(JNIEnv*e,jclass c,jlong p){(void)e;(void)c;NativeBox*b=(NativeBox*)(intptr_t)p;return b?b->value:0;}
JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_freeBox(JNIEnv*e,jclass c,jlong p){(void)e;(void)c;free((void*)(intptr_t)p);}
JNIEXPORT void JNICALL Java_ru_nsu_glushko_lab03_NativeOps_dangerousAllocate(JNIEnv*e,jclass c){(void)e;(void)c;for(;;){void*p=malloc(1024*1024);if(!p)return;memset(p,1,1024*1024);}}
