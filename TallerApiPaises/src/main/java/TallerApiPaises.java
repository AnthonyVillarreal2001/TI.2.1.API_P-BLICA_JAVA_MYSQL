import vista.FrmPais;
import javax.swing.SwingUtilities;

public class TallerApiPaises {

    public static void main(String[] args) {
        // Ejecución segura de interfaces Swing
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                FrmPais frm = new FrmPais();
                frm.setLocationRelativeTo(null); // Centra la ventana en la pantalla
                frm.setVisible(true);            // Hace visible la interfaz
            }
        });
    }

}
