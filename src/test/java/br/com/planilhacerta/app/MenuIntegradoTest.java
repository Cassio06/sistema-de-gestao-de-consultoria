package br.com.planilhacerta.app;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class MenuIntegradoTest {
    @TempDir Path base;

    private SistemaConsultoria sistema() {
        return new SistemaConsultoria(base.resolve("dados"), base.resolve("pdf"));
    }

    private void usarMenu(SistemaConsultoria sistema, String... linhas) {
        InputStream original = System.in;
        try {
            String roteiro = String.join("\n", linhas) + "\n";
            System.setIn(new ByteArrayInputStream(roteiro.getBytes(StandardCharsets.US_ASCII)));
            new MenuIntegrado(sistema).iniciar();
        } finally {
            System.setIn(original);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"1\nRASCUNHO", "1\nRASCUNHO\nRascunho\nrascunho@example.test"})
    void cancelarNoNomeOuNaCategoriaPermiteCadastrarOutroCliente(String cadastroParcial) {
        SistemaConsultoria sistema = sistema();
        usarMenu(sistema, cadastroParcial, "  /CaNcElAr  ",
                "1", "NOVO", "Novo", "novo@example.test", "1", "0");

        assertEquals(1, sistema.clientes().size());
        assertEquals("NOVO", sistema.clientes().get(0).getId());
        assertEquals("NOVO", sistema().clientes().get(0).getId());
    }

    @Test
    void cancelarNoValorDaSegundaEtapaDescartaContratoEProjetoInteiros() {
        SistemaConsultoria sistema = sistema();
        sistema.cadastrarCliente("CLI", "Cliente", "cli@example.test", false);
        usarMenu(sistema, "4", "CTR", "CLI", "PRJ", "Projeto", "3", "01/04/2026", "20/04/2026",
                "1", "2", "E1", "Primeira", "10/04/2026", "100",
                "E2", "Segunda", "20/04/2026", "/cancelar", "12", "0");

        assertTrue(sistema.contratos().isEmpty());
        assertTrue(sistema.projetos().isEmpty());
        assertTrue(sistema.clientes().get(0).getHistoricoContratos().isEmpty());
        assertFalse(Files.exists(base.resolve("dados/consultoria.json")));
    }

    @Test
    void cancelarNaDataDoPagamentoPermiteSalvarFaturaEmAberto() {
        SistemaConsultoria sistema = sistema();
        sistema.carregarDemonstracao();
        var fatura = sistema.emitirFatura("CTR-DEMO", "ETP-1", LocalDate.now());
        usarMenu(sistema, "11", fatura.getId(), fatura.getValorLiquido().toPlainString(),
                "/cancelar", "8", "0");

        assertTrue(sistema.pagamentos().isEmpty());
        SistemaConsultoria reaberto = sistema();
        assertEquals(1, reaberto.faturas().size());
        assertFalse(reaberto.faturas().get(0).isPaga());
        assertTrue(reaberto.pagamentos().isEmpty());
    }
}
