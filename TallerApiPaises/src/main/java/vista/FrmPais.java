package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;

import controlador.PaisController;
import modelo.Pais;

public class FrmPais extends JFrame {

    private JButton btnImportar, btnBuscar, btnGuardar, btnEliminar, btnLimpiar, btnFiltrar, btnReporte;
    private JTextField txtId, txtNombre, txtCapital, txtRegion, txtPoblacion, txtMoneda;
    private JComboBox<String> cbxFiltroRegion;
    private JTable tablaPaises;
    private DefaultTableModel modeloTabla;
    private TableRowSorter<DefaultTableModel> sorter;
    private PaisController controller;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> {
            new FrmPais().setVisible(true);
        });
    }

    public FrmPais() {
        controller = new PaisController();
        setTitle("Gestión de Países");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        inicializarComponentes();
        cargarTabla();
    }

    private void inicializarComponentes() {
        setLayout(new BorderLayout(15, 15));
        ((JPanel)getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        // Panel Norte: Título e Importar
        JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        JLabel lblTitulo = new JLabel("Consumo y CRUD de Países");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        btnImportar = new JButton("Importar Países");
        btnImportar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnImportar.setBackground(new Color(52, 152, 219));
        btnImportar.setForeground(Color.WHITE);
        btnImportar.setFocusPainted(false);
        btnImportar.addActionListener(e -> ejecutarImportacion());
        panelNorte.add(lblTitulo);
        panelNorte.add(btnImportar);
        add(panelNorte, BorderLayout.NORTH);

        // Panel Oeste: Formulario CRUD
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "Datos del País", 0, 0, new Font("Segoe UI", Font.BOLD, 14)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField(15); txtId.setEditable(false);
        txtNombre = new JTextField(15);
        txtCapital = new JTextField(15);
        txtRegion = new JTextField(15);
        txtPoblacion = new JTextField(15);
        txtMoneda = new JTextField(15);

        btnBuscar = new JButton("Buscar País");
        btnGuardar = new JButton("Guardar / Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        // Agregar componentes al GridBagLayout
        int row = 0;
        gbc.gridx = 0; gbc.gridy = row; panelFormulario.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; panelFormulario.add(txtId, gbc);

        gbc.gridx = 0; gbc.gridy = row; panelFormulario.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; panelFormulario.add(txtNombre, gbc);

        gbc.gridx = 1; gbc.gridy = row++; panelFormulario.add(btnBuscar, gbc);

        gbc.gridx = 0; gbc.gridy = row; panelFormulario.add(new JLabel("Capital:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; panelFormulario.add(txtCapital, gbc);

        gbc.gridx = 0; gbc.gridy = row; panelFormulario.add(new JLabel("Región:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; panelFormulario.add(txtRegion, gbc);

        gbc.gridx = 0; gbc.gridy = row; panelFormulario.add(new JLabel("Población:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; panelFormulario.add(txtPoblacion, gbc);

        gbc.gridx = 0; gbc.gridy = row; panelFormulario.add(new JLabel("Moneda:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; panelFormulario.add(txtMoneda, gbc);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; panelFormulario.add(btnGuardar, gbc);
        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; panelFormulario.add(btnEliminar, gbc);
        gbc.gridx = 1; gbc.gridy = row++; panelFormulario.add(btnLimpiar, gbc);

        add(panelFormulario, BorderLayout.WEST);

        // Panel Centro: Tabla y Filtros
        JPanel panelCentro = new JPanel(new BorderLayout(10, 10));
        
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        panelFiltros.add(new JLabel("Filtrar Región:"));
        // Se removieron "América" y "Europa" como se solicitó, conservando "Americas" y "Europe"
        cbxFiltroRegion = new JComboBox<>(new String[]{"Todas", "Americas", "Europe", "Asia", "Africa", "Oceania"});
        btnFiltrar = new JButton("Filtrar");
        btnReporte = new JButton("Generar Reporte Estadístico");
        
        btnReporte.setBackground(new Color(46, 204, 113));
        btnReporte.setForeground(Color.WHITE);
        btnReporte.setFocusPainted(false);

        panelFiltros.add(cbxFiltroRegion);
        panelFiltros.add(btnFiltrar);
        panelFiltros.add(Box.createHorizontalStrut(20));
        panelFiltros.add(btnReporte);

        panelCentro.add(panelFiltros, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new String[]{"ID", "Nombre", "Capital", "Región", "Población", "Moneda"}, 0);
        tablaPaises = new JTable(modeloTabla);
        tablaPaises.setRowHeight(25);
        tablaPaises.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaPaises.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        // Añadir TableRowSorter para el filtrado en la tabla
        sorter = new TableRowSorter<>(modeloTabla);
        tablaPaises.setRowSorter(sorter);
        
        panelCentro.add(new JScrollPane(tablaPaises), BorderLayout.CENTER);

        add(panelCentro, BorderLayout.CENTER);

        // --- EVENTOS ---
        
        btnBuscar.addActionListener(e -> buscarPais());
        btnGuardar.addActionListener(e -> guardarPais());
        btnEliminar.addActionListener(e -> eliminarPais());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnFiltrar.addActionListener(e -> filtrarPorRegion());
        btnReporte.addActionListener(e -> mostrarGraficoReporte());

        // Al hacer clic en la tabla, cargar datos en el formulario
        tablaPaises.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaVista = tablaPaises.getSelectedRow();
                if (filaVista >= 0) {
                    // Convertir el índice de la vista al índice del modelo (por si está filtrado/ordenado)
                    int fila = tablaPaises.convertRowIndexToModel(filaVista);
                    txtId.setText(modeloTabla.getValueAt(fila, 0).toString());
                    txtNombre.setText(modeloTabla.getValueAt(fila, 1).toString());
                    txtCapital.setText(modeloTabla.getValueAt(fila, 2).toString());
                    txtRegion.setText(modeloTabla.getValueAt(fila, 3).toString());
                    txtPoblacion.setText(modeloTabla.getValueAt(fila, 4).toString());
                    txtMoneda.setText(modeloTabla.getValueAt(fila, 5).toString());
                }
            }
        });
    }

    private void cargarTabla() {
        List<Pais> lista = controller.listarPaises();
        llenarTabla(lista);
    }

    private void llenarTabla(List<Pais> lista) {
        modeloTabla.setRowCount(0);
        for (Pais p : lista) {
            modeloTabla.addRow(new Object[]{p.getId(), p.getNombre(), p.getCapital(), p.getRegion(), p.getPoblacion(), p.getMoneda()});
        }
    }

    private void buscarPais() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese un nombre para buscar.");
            // Limpiar filtro si el campo está vacío
            sorter.setRowFilter(null);
            return;
        }

        // 1. Filtrar la tabla JTable localmente por el nombre ingresado
        sorter.setRowFilter(RowFilter.regexFilter("(?i)" + nombre, 1));

        // 2. Realizar la búsqueda remota
        btnBuscar.setText("Buscando...");
        btnBuscar.setEnabled(false);

        SwingWorker<Pais, Void> worker = new SwingWorker<Pais, Void>() {
            @Override
            protected Pais doInBackground() throws Exception {
                return controller.buscarPaisPorNombreAPI(nombre);
            }
            @Override
            protected void done() {
                try {
                    Pais p = get();
                    if (p != null) {
                        txtCapital.setText(p.getCapital());
                        txtRegion.setText(p.getRegion());
                        txtPoblacion.setText(String.valueOf(p.getPoblacion()));
                        txtMoneda.setText(p.getMoneda());
                        JOptionPane.showMessageDialog(FrmPais.this, "País encontrado y cargado en el formulario.");
                    } else {
                        JOptionPane.showMessageDialog(FrmPais.this, "El país no se encontró en la búsqueda remota.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                btnBuscar.setText("Buscar País");
                btnBuscar.setEnabled(true);
            }
        };
        worker.execute();
    }

    private void guardarPais() {
        try {
            String nombre = txtNombre.getText();
            String capital = txtCapital.getText();
            String region = txtRegion.getText();
            long poblacion = Long.parseLong(txtPoblacion.getText().isEmpty() ? "0" : txtPoblacion.getText());
            String moneda = txtMoneda.getText();

            Pais p = new Pais(nombre, capital, region, poblacion, moneda);

            if (txtId.getText().isEmpty()) {
                // Crear
                if (controller.crearPais(p)) {
                    JOptionPane.showMessageDialog(this, "País guardado exitosamente.");
                } else {
                    JOptionPane.showMessageDialog(this, "Error al guardar el país.");
                }
            } else {
                // Actualizar
                p.setId(Integer.parseInt(txtId.getText()));
                if (controller.actualizarPais(p)) {
                    JOptionPane.showMessageDialog(this, "País actualizado exitosamente.");
                } else {
                    JOptionPane.showMessageDialog(this, "Error al actualizar el país.");
                }
            }
            limpiarFormulario();
            cargarTabla();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en los datos: " + e.getMessage());
        }
    }

    private void eliminarPais() {
        if (!txtId.getText().isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar este país?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                int id = Integer.parseInt(txtId.getText());
                if (controller.eliminarPais(id)) {
                    JOptionPane.showMessageDialog(this, "País eliminado.");
                    limpiarFormulario();
                    cargarTabla();
                } else {
                    JOptionPane.showMessageDialog(this, "Error al eliminar.");
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un país de la tabla para eliminar.");
        }
    }

    private void limpiarFormulario() {
        txtId.setText("");
        txtNombre.setText("");
        txtCapital.setText("");
        txtRegion.setText("");
        txtPoblacion.setText("");
        txtMoneda.setText("");
        tablaPaises.clearSelection();
        sorter.setRowFilter(null); // Quitar cualquier filtro de la tabla
    }

    private void filtrarPorRegion() {
        String region = cbxFiltroRegion.getSelectedItem().toString();
        if ("Todas".equals(region)) {
            cargarTabla();
        } else {
            List<Pais> filtrados = controller.listarPorRegion(region);
            llenarTabla(filtrados);
        }
        // Quitar el filtro de texto si se cambia la región
        sorter.setRowFilter(null);
    }

    private void mostrarGraficoReporte() {
        List<Pais> todos = controller.listarPaises();
        if (todos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay países registrados para generar el gráfico.");
            return;
        }

        // Preparar Dataset para JFreeChart
        DefaultPieDataset dataset = new DefaultPieDataset();
        Map<String, Integer> conteoPorRegion = new HashMap<>();
        Pais masPoblado = todos.get(0);

        for (Pais p : todos) {
            String reg = p.getRegion();
            conteoPorRegion.put(reg, conteoPorRegion.getOrDefault(reg, 0) + 1);
            if (p.getPoblacion() > masPoblado.getPoblacion()) {
                masPoblado = p;
            }
        }

        String regionMasPaises = "";
        int maxPaises = 0;
        for (Map.Entry<String, Integer> entry : conteoPorRegion.entrySet()) {
            dataset.setValue(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue());
            if (entry.getValue() > maxPaises) {
                maxPaises = entry.getValue();
                regionMasPaises = entry.getKey();
            }
        }

        // Crear el Gráfico
        JFreeChart pieChart = ChartFactory.createPieChart(
                "Distribución de Países por Región", 
                dataset, 
                true, true, false);

        ChartPanel chartPanel = new ChartPanel(pieChart);
        chartPanel.setPreferredSize(new Dimension(600, 400));

        // Preparar panel de resumen inferior
        JPanel pnlResumen = new JPanel(new GridLayout(2, 1));
        pnlResumen.setBorder(new EmptyBorder(10, 10, 10, 10));
        pnlResumen.setBackground(Color.WHITE);
        pnlResumen.add(new JLabel("<html><b>Región con más países:</b> " + regionMasPaises + " (" + maxPaises + ")</html>"));
        pnlResumen.add(new JLabel("<html><b>País más poblado:</b> " + masPoblado.getNombre() + " (" + masPoblado.getPoblacion() + " habitantes)</html>"));

        // Mostrar en un JDialog
        JDialog dialog = new JDialog(this, "Reporte Estadístico", true);
        dialog.setLayout(new BorderLayout());
        dialog.add(chartPanel, BorderLayout.CENTER);
        dialog.add(pnlResumen, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void ejecutarImportacion() {
        btnImportar.setEnabled(false);
        btnImportar.setText("Descargando...");

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controller.importarPaises();
                return null;
            }
            @Override
            protected void done() {
                btnImportar.setEnabled(true);
                btnImportar.setText("Importar Países");
                JOptionPane.showMessageDialog(FrmPais.this, "¡Importación finalizada con éxito!");
                cargarTabla();
            }
        };
        worker.execute();
    }
}