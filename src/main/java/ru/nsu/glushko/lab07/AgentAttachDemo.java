package ru.nsu.glushko.lab07;

import com.sun.tools.attach.VirtualMachine;
import java.nio.file.Path;

/** CI and local demonstration of dynamic loading through agentmain. */
public final class AgentAttachDemo {
    private AgentAttachDemo() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Pass the path to the agent JAR");
        String pid = Long.toString(ProcessHandle.current().pid());
        VirtualMachine vm = VirtualMachine.attach(pid);
        try {
            vm.loadAgent(Path.of(args[0]).toAbsolutePath().toString());
        } finally {
            vm.detach();
        }
        System.out.println(AgentDemo.greet("Attach API"));
    }
}
