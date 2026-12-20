package ru.nsu.glushko.lab04;
import java.util.*;
public final class MatrixBenchmark{
 static double[] mul(double[]a,double[]b,int n){double[]c=new double[n*n];for(int i=0;i<n;i++)for(int k=0;k<n;k++){double x=a[i*n+k];for(int j=0;j<n;j++)c[i*n+j]+=x*b[k*n+j];}return c;}
 static double[] random(int n,Random r){double[]a=new double[n*n];for(int i=0;i<a.length;i++)a[i]=r.nextDouble();return a;}
 public static void main(String[]z){for(int n:new int[]{128,1024}){Random r=new Random(7);double[]a=random(n,r),b=random(n,r);mul(a,b,n);NativeMatrix.multiply(a,b,n);for(int k=0;k<3;k++){long t=System.nanoTime();double[]j=mul(a,b,n);long jt=System.nanoTime()-t;t=System.nanoTime();double[]c=NativeMatrix.multiply(a,b,n);long ct=System.nanoTime()-t;if(Math.abs(j[j.length-1]-c[c.length-1])>1e-8)throw new AssertionError("Mismatch");System.out.printf(Locale.ROOT,"n=%d run=%d Java=%.3fms JNI/C=%.3fms%n",n,k,jt/1e6,ct/1e6);}}}
}