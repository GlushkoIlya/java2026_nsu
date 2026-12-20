package ru.nsu.glushko.lab09;
import java.util.*;
public final class AnalysisExample{public int sumPositive(int[]v){if(v==null)return 0;int s=0;for(int x:v)if(x>0)s+=x;return s;}public Optional<String> normalize(String v){return Optional.ofNullable(v).map(String::trim).filter(s->!s.isEmpty()).map(String::toLowerCase);}}