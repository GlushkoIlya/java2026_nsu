package ru.nsu.glushko.lab05;
import java.util.*;
public final class BytecodeDemo{
 public static int stringLength(String s){return s==null?0:s.length();}public static int callValue(Value v){return v.value();}public static void change(Value v,int n){v.value=n;}
 public static final class Value{public int value;public Value(int v){value=v;}public int value(){return value;}public String toString(){return Integer.toString(value);}}
 public static void main(String[]a){Random r=new Random(42);List<Value>v=new ArrayList<>();for(int i=0;i<12;i++)v.add(new Value(r.nextInt(100)));for(int i=1;i<v.size();i++){Value key=v.get(i);int j=i-1;while(j>=0&&v.get(j).value>key.value){v.set(j+1,v.get(j));j--;}v.set(j+1,key);}System.out.println(v);}
}