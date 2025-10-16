
package app;

import com.fasterxml.jackson.databind.ObjectMapper;
import entidades.*;
import javax.swing.*;
import javax.swing.tree.*;
import java.awt.*;
import java.io.*;
import java.util.List;

public class FrmMusica extends JFrame {
    private JTree arbol;
    private JLabel lblImagen;
    private DefaultMutableTreeNode nodoRaiz;
    private List<Artista> artistas;

    public FrmMusica() {
        setTitle("Colección de Música");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        nodoRaiz = new DefaultMutableTreeNode("Artistas");
        arbol = new JTree(nodoRaiz);
        lblImagen = new JLabel("", JLabel.CENTER);

        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(arbol), lblImagen);
        sp.setDividerLocation(300);
        add(sp, BorderLayout.CENTER);

        JButton btnReproducir = new JButton("Reproducir Canción");
        btnReproducir.addActionListener(e -> btnReproducirCancion());
        add(btnReproducir, BorderLayout.SOUTH);

        cargarDatos();
        setVisible(true);
    }

    private void cargarDatos() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            File archivo = new File("src/datos/Musica.json");
            artistas = mapper.readValue(archivo,
                mapper.getTypeFactory().constructCollectionType(List.class, Artista.class));

            DefaultTreeModel model = (DefaultTreeModel) arbol.getModel();
            DefaultMutableTreeNode root = (DefaultMutableTreeNode) model.getRoot();
            root.removeAllChildren();

            for (Artista art : artistas) {
                DefaultMutableTreeNode nodoArt = new DefaultMutableTreeNode(art.getNombre());
                if (art.getCanciones() != null) {
                    for (Cancion c : art.getCanciones()) {
                        nodoArt.add(new DefaultMutableTreeNode(c.getTitulo()));
                    }
                }
                root.add(nodoArt);
            }
            model.reload();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e);
        }
    }

    private String obtenerArtista(DefaultMutableTreeNode nodo) {
        while (nodo != null) {
            if (nodo.getParent() != null && nodo.getParent().toString().equals("Artistas")) {
                return nodo.toString();
            }
            nodo = (DefaultMutableTreeNode) nodo.getParent();
        }
        return "";
    }

    private void btnReproducirCancion() {
        DefaultMutableTreeNode nodoSeleccionado = (DefaultMutableTreeNode) arbol.getLastSelectedPathComponent();
        if (nodoSeleccionado == null) return;
        String artista = obtenerArtista(nodoSeleccionado);
        String titulo = nodoSeleccionado.toString();
        if (artista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Selecciona un artista o una canción dentro de un artista.");
            return;
        }
        // Ruta: src/canciones/<Artista> - <Titulo>.mp3
        String ruta = "src/canciones/" + artista + " - " + titulo + ".mp3";
        File f = new File(ruta);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(this, "No se encontró la canción: " + ruta);
            return;
        }
        ReproductorAudio.reproducir(ruta);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmMusica());
    }
}
