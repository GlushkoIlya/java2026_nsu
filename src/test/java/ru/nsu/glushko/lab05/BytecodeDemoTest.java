package ru.nsu.glushko.lab05;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class BytecodeDemoTest{@Test void valueMethods(){var v=new BytecodeDemo.Value(2);BytecodeDemo.change(v,8);assertEquals(8,BytecodeDemo.callValue(v));assertEquals(0,BytecodeDemo.stringLength(null));assertEquals(3,BytecodeDemo.stringLength("abc"));}}