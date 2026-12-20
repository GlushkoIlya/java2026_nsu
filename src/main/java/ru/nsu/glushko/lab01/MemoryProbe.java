package ru.nsu.glushko.lab01;
import java.io.*;import java.nio.file.*;import java.util.*;
public final class MemoryProbe {
 static final class Payload {byte[] bytes;String label;int[] values;Payload(int n){bytes=new byte[n];label="payload-"+n;values=new int[n/4];}}
 public static void main(String[] args)throws Exception{int samples=args.length==0?1000:Integer.parseInt(args[0]);Runtime r=Runtime.getRuntime();List<Payload> keep=new ArrayList<>();try(PrintWriter w=new PrintWriter(Files.newBufferedWriter(Path.of("memory.csv")))){w.println("sample,max_bytes,total_bytes,free_bytes,used_bytes");for(int i=0;i<samples;i++){keep.add(new Payload(65536));long max=r.maxMemory(),total=r.totalMemory(),free=r.freeMemory();w.printf(Locale.ROOT,"%d,%d,%d,%d,%d%n",i,max,total,free,total-free);if(keep.size()>64)keep.remove(0);if(i%10==0)Thread.sleep(10);}}}
}