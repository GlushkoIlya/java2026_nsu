package ru.nsu.glushko.lab02;
import java.util.*;
public final class HeapAndThreadsDemo {
 static final class Singleton{static final Singleton INSTANCE=new Singleton();final String name="one";}
 static final class Bean{String name;byte[] bytes=new byte[4096];ArrayList<Integer> list=new ArrayList<>();int count;long stamp;Bean self,next;Bean(String n){name=n;self=this;for(int i=0;i<8;i++)list.add(i);}}
 static final List<Bean> roots=Collections.synchronizedList(new ArrayList<>());
 public static void main(String[] args)throws Exception{boolean oom=Arrays.asList(args).contains("--oom");Bean first=null,prev=null;for(int i=0;i<12;i++){Bean b=new Bean("bean-"+i);if(first==null)first=b;if(prev!=null)prev.next=b;prev=b;roots.add(b);Thread t=new Thread(()->{Singleton s=Singleton.INSTANCE;Bean local=new Bean(s.name);while(true){try{Thread.sleep(60000);}catch(InterruptedException e){Thread.currentThread().interrupt();return;}if(local.count++<0)System.out.println(local.name);}},"lab02-sleeper-"+i);t.start();}prev.next=first;if(oom){List<byte[]> leak=new ArrayList<>();while(true)leak.add(new byte[1024*1024]);}System.out.println("PID="+ProcessHandle.current().pid());new java.util.concurrent.CountDownLatch(1).await();}
}