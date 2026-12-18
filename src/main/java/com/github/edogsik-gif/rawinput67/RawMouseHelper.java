package com.github.edogsikgif.rawinput67;

import net.java.games.input.Controller;
import net.java.games.input.ControllerEnvironment;
import net.java.games.input.Mouse;
import net.minecraft.util.MouseHelper;

import java.util.concurrent.atomic.AtomicInteger;

public class RawMouseHelper extends MouseHelper {

    private volatile Mouse activeMouse;
    private volatile boolean needRescan = true;
    private final AtomicInteger dx = new AtomicInteger(0);
    private final AtomicInteger dy = new AtomicInteger(0);

    public RawMouseHelper() {
        Thread pollThread = new Thread(this::pollLoop, "RawInput-Poll-Thread");
        pollThread.setDaemon(true);
        pollThread.start();
    }

    public void rescan() {
        needRescan = true;
    }

    private void pollLoop() {
        while (true) {
            try {
                if (needRescan) {
                    findMouse();
                    needRescan = false;
                }

                Mouse mouse = activeMouse;
                if (mouse != null) {
                    if (!mouse.poll()) {
                        needRescan = true;
                        Thread.sleep(50);
                        continue;
                    }
                    int x = (int) mouse.getX().getPollData();
                    int y = (int) mouse.getY().getPollData();
                    if (x != 0) dx.addAndGet(x);
                    if (y != 0) dy.addAndGet(y);
                }

                Thread.sleep(1);
            } catch (Exception e) {
                needRescan = true;
                try {
                    Thread.sleep(200);
                } catch (InterruptedException ignored) {
                }
            }
        }
    }

    private void findMouse() {
        Controller[] controllers = ControllerEnvironment.getDefaultEnvironment().getControllers();
        for (Controller c : controllers) {
            if (c.getType() == Controller.Type.MOUSE && c instanceof Mouse) {
                activeMouse = (Mouse) c;
                return;
            }
        }
        activeMouse = null;
    }

    @Override
    public void mouseXYChange() {
        if (activeMouse != null) {
            this.deltaX = dx.getAndSet(0);
            this.deltaY = -dy.getAndSet(0);
        } else {
            super.mouseXYChange();
        }
    }
}
