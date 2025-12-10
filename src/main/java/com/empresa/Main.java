package com.empresa.logistica;

import com.empresa.logistica.entidade.Entrega;
import com.empresa.logistica.entidade.TipoFrete;
import com.empresa.logistica.frete.CalculadoraFrete;
import com.empresa.logistica.frete.FreteRegistry;
import com.empresa.logistica.promocao.PromocaoService;
import com.empresa.logistica.promocao.DescontoPesoElevado;
import com.empresa.logistica.service.EtiquetaService;
import com.empresa.logistica.service.format.EtiquetaFormatter;
import com.empresa.logistica.service.format.EtiquetaPadraoFormatter;

import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {

        try {
            // 1. Criar entrega válida
            Entrega entrega = new Entrega(
                    "Av. Paulista, 1000 - São Paulo",
                    "Rio de Janeiro - Centro",
                    new BigDecimal("12.5"),
                    TipoFrete.EXPRESSO
            );

            // 2. Obter a calculadora correta automaticamente via registry (OCP)
            CalculadoraFrete calculadora = FreteRegistry.obterCalculadora(entrega.getTipoFrete());

            // 3. Aplicar promoções configuradas
            PromocaoService promocaoService = new PromocaoService();
            promocaoService.adicionarRegra(new DescontoPesoElevado());

            BigDecimal pesoComDesconto = promocaoService.aplicarRegras(entrega.getPeso());
            entrega = entrega.comPesoAjustado(pesoComDesconto);

            // 4. Gerar etiqueta com formatter (extensível)
            EtiquetaFormatter formatter = new EtiquetaPadraoFormatter();
            EtiquetaService etiquetaService = new EtiquetaService(formatter, calculadora);

            System.out.println("\n=== ETIQUETA GERADA ===");
            System.out.println(etiquetaService.gerarEtiqueta(entrega));

            System.out.println("\n=== RESUMO DO PEDIDO ===");
            System.out.println(etiquetaService.gerarResumo(entrega));

        } catch (Exception ex) {
            System.out.println("Erro durante a execução: " + ex.getMessage());
        }
    }
}
