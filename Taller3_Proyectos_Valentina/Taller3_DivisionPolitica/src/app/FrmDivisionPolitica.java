
package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import entidades.*;
import javax.swing.*;
import javax.swing.tree.*;
import java.awt.*;
import java.io.*;
import java.util.List;

public class FrmDivisionPolitica extends JFrame {
    private JTree arbol;
    private JLabel lblMapa;
    private DefaultMutableTreeNode nodoRaiz;
    private List<Pais> paises;

    public FrmDivisionPolitica() {
        setTitle("División Política Mundial");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        nodoRaiz = new DefaultMutableTreeNode("Países");
        arbol = new JTree(nodoRaiz);
        lblMapa = new JLabel("", JLabel.CENTER);

        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(arbol), lblMapa);
        sp.setDividerLocation(300);
        add(sp, BorderLayout.CENTER);

        JButton btnHimno = new JButton("Reproducir Himno");
        btnHimno.addActionListener(e -> btnReproducirHimno());
        add(btnHimno, BorderLayout.SOUTH);

        cargarDatos();
        setVisible(true);
    }

    private void cargarDatos() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            File archivo = new File("src/datos/DivisionPolitica.json");
            paises = mapper.readValue(archivo,
                mapper.getTypeFactory().constructCollectionType(List.class, Pais.class));

            DefaultTreeModel model = (DefaultTreeModel) arbol.getModel();
            DefaultMutableTreeNode root = (DefaultMutableTreeNode) model.getRoot();
            root.removeAllChildren();

            for (Pais pais : paises) {
                DefaultMutableTreeNode nodoPais = new DefaultMutableTreeNode(pais.getNombre());
                if (pais.getRegiones() != null) {
                    for (Region region : pais.getRegiones()) {
                        DefaultMutableTreeNode nodoRegion = new DefaultMutableTreeNode(region.getNombre());
                        if (region.getCiudades() != null) {
                            for (Ciudad ciudad : region.getCiudades()) {
                                nodoRegion.add(new DefaultMutableTreeNode(ciudad.getNombre()));
                            }
                        }
                        nodoPais.add(nodoRegion);
                    }
                }
                root.add(nodoPais);
            }
            model.reload();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e);
        }
    }

    private String obtenerPais(DefaultMutableTreeNode nodo) {
        while (nodo != null) {
            if (nodo.getParent() != null && nodo.getParent().toString().equals("Países")) {
                return nodo.toString();
            }
            nodo = (DefaultMutableTreeNode) nodo.getParent();
        }
        return "";
    }

    private void btnReproducirHimno() {
        DefaultMutableTreeNode nodoSeleccionado = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
        if (nodoSeleccionado == null) return;
        String pais = obtenerPais(nodoSeleccionado);
        if (pais.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un país o una ciudad dentro de un país.");
            return;
        }
        String ruta = "src/himnos/" + pais + ".mp3";
        File f = new File(ruta);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(this, "No se encontró el himno para: " + pais + "\nRuta esperada: " + ruta);
            return;
        }
        ReproductorAudio.reproducir(ruta);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmDivisionPolitica());
    }
}
