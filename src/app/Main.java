package app;

import java.awt.image.BufferedImage;
import java.time.LocalDate;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import controller.HospedeController;
import controller.PrincipalController;
import controller.QuartoController;
import controller.ReservaController;
import model.FormaPagamento;
import model.Hospede;
import model.HospedeRepositorio;
import model.Quarto;
import model.QuartoRepositorio;
import model.Reserva;
import model.ReservaRepositorio;
import model.TipoQuarto;
import view.PrincipalView;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            usarVisualDoSistema();

            // Model: os três repositórios (os dados vivem aqui, na memória)
            QuartoRepositorio quartos = new QuartoRepositorio();
            HospedeRepositorio hospedes = new HospedeRepositorio();
            ReservaRepositorio reservas = new ReservaRepositorio();
            carregarDadosDeExemplo(quartos, hospedes, reservas);

            // View: uma janela só, com quatro abas
            PrincipalView view = new PrincipalView();
            view.setIconImage(iconeTransparente()); // tira o ícone (Java/pinguim) do topo da janela

            // Controller: liga cada aba ao seu repositório
            QuartoController quartoController =
                    new QuartoController(view.getPainelQuartos(), quartos, reservas);
            HospedeController hospedeController =
                    new HospedeController(view.getPainelHospedes(), hospedes, reservas);
            ReservaController reservaController =
                    new ReservaController(view.getPainelReservas(), reservas, hospedes, quartos);
            new PrincipalController(view, quartoController, hospedeController, reservaController,
                    quartos, hospedes, reservas);

            view.setVisible(true);
        });
    }

    /** Imagem 100% transparente: faz o ícone do topo da janela (e da barra de tarefas) ficar invisível. */
    private static BufferedImage iconeTransparente() {
        return new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
    }

    /** Usa a aparência do sistema operacional (Windows, Mac...) em vez da aparência padrão do Java. */
    private static void usarVisualDoSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // sem problema: fica com a aparência padrão
        }
    }

    /** Alguns dados para as telas não começarem vazias. Pode apagar a chamada a este método. */
    private static void carregarDadosDeExemplo(QuartoRepositorio quartos, HospedeRepositorio hospedes,
                                               ReservaRepositorio reservas) {
        Quarto chale = new Quarto("Chalé Vista da Serra", "Urubici", TipoQuarto.CHALE, 380, 4,
                "Chalé aconchegante com lareira e vista para as montanhas.", true, true, true, false);
        Quarto apto = new Quarto("Apartamento Beira-Mar", "Balneário Camboriú", TipoQuarto.APARTAMENTO, 290, 4,
                "A duas quadras da praia, com varanda e churrasqueira.", true, false, true, true);
        Quarto suite = new Quarto("Suíte Presidencial", "Florianópolis", TipoQuarto.SUITE, 650, 2,
                "Suíte ampla com banheira de hidromassagem e vista para o mar.", true, true, true, true);
        Quarto standard = new Quarto("Quarto Centro Histórico", "Blumenau", TipoQuarto.STANDARD, 140, 2,
                "Quarto simples e confortável, perto das principais atrações.", true, true, false, true);
        Quarto luxo = new Quarto("Quarto Luxo Lagoa", "Florianópolis", TipoQuarto.LUXO, 420, 3,
                "Decoração moderna e café servido no quarto.", true, true, true, true);
        chale.avaliar(5);
        chale.avaliar(4);
        suite.avaliar(5);
        apto.avaliar(4);
        quartos.adicionar(chale);
        quartos.adicionar(apto);
        quartos.adicionar(suite);
        quartos.adicionar(standard);
        quartos.adicionar(luxo);

        Hospede ana = new Hospede("Ana Souza", "111.222.333-44", "(47) 99999-1111",
                "ana@email.com", "Brasil", true);
        Hospede carlos = new Hospede("Carlos Lima", "555.666.777-88", "(47) 98888-2222",
                "carlos@email.com", "Brasil", false);
        Hospede lucia = new Hospede("Lucía Fernández", "999.888.777-66", "(48) 97777-3333",
                "lucia@email.com", "Argentina", false);
        hospedes.adicionar(ana);
        hospedes.adicionar(carlos);
        hospedes.adicionar(lucia);

        // as datas são relativas a hoje, para sempre haver uma reserva concluída, uma em andamento e futuras
        LocalDate hoje = LocalDate.now();
        reservas.adicionar(new Reserva(ana, chale, hoje.minusDays(10), hoje.minusDays(7), 2, FormaPagamento.PIX));
        reservas.adicionar(new Reserva(carlos, apto, hoje.minusDays(1), hoje.plusDays(2), 2, FormaPagamento.CARTAO));
        reservas.adicionar(new Reserva(lucia, suite, hoje.plusDays(5), hoje.plusDays(12), 2, FormaPagamento.PIX));
        reservas.adicionar(new Reserva(ana, luxo, hoje.plusDays(20), hoje.plusDays(22), 1, FormaPagamento.DINHEIRO));
    }
}