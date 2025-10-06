import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class Main {

    private JFrame frame;
    private JPanel panel;
    private CelulaButton[][] grid;
    private int linhas = 8;
    private int colunas = 8;
    private int totalMinas = 10;
    private boolean jogoAtivo = true;

    public Main() {
        frame = new JFrame("Campo Minado");
        panel = new JPanel();
        panel.setLayout(new GridLayout(linhas, colunas));
        grid = new CelulaButton[linhas][colunas];

        // Inicializa botões e adiciona ao painel
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                CelulaButton btn = new CelulaButton(i, j);
                btn.setFont(new Font("Arial", Font.BOLD, 20));
                btn.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        if (!jogoAtivo) return;
                        if (SwingUtilities.isRightMouseButton(e)) {
                            btn.toggleBandeira();
                        } else if (SwingUtilities.isLeftMouseButton(e)) {
                            abrirCelula(btn);
                        }
                    }
                });
                grid[i][j] = btn;
                panel.add(btn);
            }
        }

        colocarMinas();
        calcularMinasProximas();

        frame.add(panel);
        frame.setSize(500, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    private void colocarMinas() {
        Random rand = new Random();
        int minasColocadas = 0;
        while (minasColocadas < totalMinas) {
            int i = rand.nextInt(linhas);
            int j = rand.nextInt(colunas);
            if (!grid[i][j].temMina()) {
                grid[i][j].setMina(true);
                minasColocadas++;
            }
        }
    }

    private void calcularMinasProximas() {
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                if (!grid[i][j].temMina()) {
                    int count = 0;
                    for (int x = -1; x <= 1; x++) {
                        for (int y = -1; y <= 1; y++) {
                            int ni = i + x;
                            int nj = j + y;
                            if (ni >= 0 && ni < linhas && nj >= 0 && nj < colunas) {
                                if (grid[ni][nj].temMina()) count++;
                            }
                        }
                    }
                    grid[i][j].setMinasProximas(count);
                }
            }
        }
    }

    private void abrirCelula(CelulaButton btn) {
        if (btn.isAberta() || btn.temBandeira()) return;

        btn.setAberta(true);
        if (btn.temMina()) {
            btn.setText("💣");
            btn.setBackground(Color.RED);
            fimDeJogo(false);
        } else {
            if (btn.getMinasProximas() > 0) {
                btn.setText(String.valueOf(btn.getMinasProximas()));
                btn.setEnabled(false);
            } else {
                btn.setEnabled(false);
                // Abrir células vizinhas automaticamente
                for (int x = -1; x <= 1; x++) {
                    for (int y = -1; y <= 1; y++) {
                        int ni = btn.getLinha() + x;
                        int nj = btn.getColuna() + y;
                        if (ni >= 0 && ni < linhas && nj >= 0 && nj < colunas) {
                            abrirCelula(grid[ni][nj]);
                        }
                    }
                }
            }
            verificarVitoria();
        }
    }

    private void verificarVitoria() {
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                if (!grid[i][j].temMina() && !grid[i][j].isAberta()) return;
            }
        }
        fimDeJogo(true);
    }

    private void fimDeJogo(boolean venceu) {
        jogoAtivo = false;
        // Revela todas as minas
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                if (grid[i][j].temMina()) {
                    grid[i][j].setText("💣");
                    grid[i][j].setBackground(Color.LIGHT_GRAY);
                }
            }
        }
        if (venceu) {
            JOptionPane.showMessageDialog(frame, "Parabéns! Você venceu!");
        } else {
            JOptionPane.showMessageDialog(frame, "Você perdeu! Tente novamente.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}

// Classe para representar cada célula do tabuleiro
class CelulaButton extends JButton {
    private int linha, coluna;
    private boolean mina = false;
    private boolean aberta = false;
    private boolean bandeira = false;
    private int minasProximas = 0;

    public CelulaButton(int linha, int coluna) {
        this.linha = linha;
        this.coluna = coluna;
    }

    public int getLinha() { return linha; }
    public int getColuna() { return coluna; }
    public boolean temMina() { return mina; }
    public void setMina(boolean mina) { this.mina = mina; }
    public boolean isAberta() { return aberta; }
    public void setAberta(boolean aberta) { this.aberta = aberta; }
    public boolean temBandeira() { return bandeira; }

    public int getMinasProximas() { return minasProximas; }
    public void setMinasProximas(int count) { this.minasProximas = count; }

    public void toggleBandeira() {
        if (aberta) return;
        bandeira = !bandeira;
        setText(bandeira ? "🚩" : "");
    }
}