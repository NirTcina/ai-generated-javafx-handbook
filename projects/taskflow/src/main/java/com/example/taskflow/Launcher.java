package com.example.taskflow;

/**
 * 非 Application 子类的启动器。
 *
 * <p>把 JavaFX 应用打成普通 jar 后，如果 main class 直接继承 Application，
 * 某些 JDK 会检查到 JavaFX 运行时缺失并拒绝启动。用一个普通类做入口，
 * 再委托给 TaskFlowApp，可以避开这个限制；模块化运行时则不受影响。</p>
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        TaskFlowApp.main(args);
    }
}
