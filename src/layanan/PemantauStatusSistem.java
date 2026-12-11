package layanan;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 *
 * @author Lenovo Thinkpad
 */
// Dibantu AI untuk thread latar belakang aman dihentikan (AtomicBoolean + daemon) sesuai Job Sheet 10
public class PemantauStatusSistem implements Runnable {
    private final long jedaMilidetik;
    private final Consumer<String> pelaporStatus;
    private final AtomicBoolean aktif = new AtomicBoolean(false);
    private Thread thread;

    public PemantauStatusSistem(long jedaMilidetik, Consumer<String> pelaporStatus) {
        this.jedaMilidetik = jedaMilidetik;
        this.pelaporStatus = pelaporStatus;
    }

    public void mulai() {
        if (aktif.get()) {
            return;
        }
        aktif.set(true);
        thread = new Thread(this, "pemantau-spk-bibit");
        thread.setDaemon(true);
        thread.start();
    }

    public void hentikan() {
        aktif.set(false);
        if (thread != null) {
            thread.interrupt();
        }
    }

    @Override
    public void run() {
        while (aktif.get()) {
            try {
                if (pelaporStatus != null) {
                    pelaporStatus.accept("Siap | Mode SAW Aktif (Database Terhubung)");
                }
                Thread.sleep(jedaMilidetik);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
