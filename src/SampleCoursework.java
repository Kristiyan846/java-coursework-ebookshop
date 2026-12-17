import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class SampleCoursework {
    JScrollPane scrollPane;
    JTable table;

    // Параметри за връзка (за университетската зала; смени при локален SQL Server)
    String connectionUrl =
            "jdbc:sqlserver://localhost\\SQLEXPRESS;"
            + "DatabaseName=ebookshop; encrypt=true;"
            + "trustServerCertificate=true; user=sa; password=infdb@dm1n";

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // Първо меню: File
        JMenu menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);

        JMenuItem menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        menu.add(menuItem);
        menuBar.add(menu);

        // Второ меню: Data
        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);

        menuItem = new JMenuItem("Create new", KeyEvent.VK_N);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createNew();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Delete row", KeyEvent.VK_D);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteRow();
            }
        });
        menu.add(menuItem);

        menuItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        menuItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshTable();
            }
        });
        menu.add(menuItem);

        menuBar.add(menu);
        return menuBar;
    }

    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(500, 100));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        scrollPane = new JScrollPane(table);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        return contentPane;
    }

    /**
     * Извличане на данните от таблица books и създаване на модел за JTable.
     */
    private TableModel selectData() {
        String strSelect = "select * from books order by id";

        try (
            Connection conn = DriverManager.getConnection(connectionUrl);
            Statement stmt = conn.createStatement();
            ResultSet rset = stmt.executeQuery(strSelect)
        ) {
            Vector<String> columnNames = new Vector<>();
            columnNames.add("ID");
            columnNames.add("Title");
            columnNames.add("Author");
            columnNames.add("Price");
            columnNames.add("Qty");

            Vector<Vector<String>> data = new Vector<>();

            while (rset.next()) {
                int id = rset.getInt("id");
                String title = rset.getString("title");
                String author = rset.getString("author");
                double price = rset.getDouble("price");
                int qty = rset.getInt("qty");

                Vector<String> currentRow = new Vector<>();
                currentRow.add(id + "");
                currentRow.add(title);
                currentRow.add(author);
                currentRow.add(price + "");
                currentRow.add(qty + "");

                data.add(currentRow);
            }

            return new DefaultTableModel(data, columnNames);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }

        return new DefaultTableModel();
    }

    /**
     * Обновяване на таблицата.
     */
    private void refreshTable() {
        table.setModel(selectData());
    }

    /**
     * Създаване на UI за вмъкване на данни.
     */
    private void createNew() {
        JFrame frame = new JFrame("Create new");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new FlowLayout());

        panel.add(new JLabel("ID"));
        JTextField tfId = new JTextField(4);
        panel.add(tfId);

        panel.add(new JLabel("Title"));
        JTextField tfTitle = new JTextField(20);
        panel.add(tfTitle);

        panel.add(new JLabel("Author"));
        JTextField tfAuthor = new JTextField(20);
        panel.add(tfAuthor);

        panel.add(new JLabel("Price"));
        JTextField tfPrice = new JTextField(6);
        panel.add(tfPrice);

        panel.add(new JLabel("Qty"));
        JTextField tfQty = new JTextField(4);
        panel.add(tfQty);

        JButton bInsert = new JButton("Вмъкни");
        bInsert.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    int id = Integer.parseInt(tfId.getText().trim());
                    String title = tfTitle.getText().trim();
                    String author = tfAuthor.getText().trim();
                    float price = Float.parseFloat(tfPrice.getText().trim());
                    int qty = Integer.parseInt(tfQty.getText().trim());

                    if (insertData(id, title, author, price, qty)) {
                        refreshTable();
                        frame.dispose();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, ex.toString());
                }
            }
        });
        panel.add(bInsert);

        frame.setContentPane(panel);
        frame.pack();
        frame.setVisible(true);
    }

    /**
     * Изтриване на избрания ред от таблицата.
     */
    private void deleteRow() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(scrollPane, "Моля, изберете ред от таблицата за изтриване.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        String sqlDelete = "delete from books where id=?";

        try (
            Connection conn = DriverManager.getConnection(connectionUrl);
            PreparedStatement pstmt = conn.prepareStatement(sqlDelete)
        ) {
            int id = Integer.parseInt(table.getModel().getValueAt(modelRow, 0).toString());
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            refreshTable();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
    }

    /**
     * Вмъкване на нов ред в таблицата books.
     */
    private boolean insertData(int id, String title, String author, float price, int qty) {
        String sqlInsert = "insert into books (id, title, author, price, qty) values (?, ?, ?, ?, ?)";

        try (
            Connection conn = DriverManager.getConnection(connectionUrl);
            PreparedStatement pstmt = conn.prepareStatement(sqlInsert)
        ) {
            pstmt.setInt(1, id);
            pstmt.setString(2, title);
            pstmt.setString(3, author);
            pstmt.setFloat(4, price);
            pstmt.setInt(5, qty);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }

        return false;
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("CourseWork Demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        SampleCoursework demo = new SampleCoursework();
        frame.setJMenuBar(demo.createMenuBar());
        frame.setContentPane(demo.createContentPane());

        frame.pack();
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGUI();
            }
        });
    }
}
