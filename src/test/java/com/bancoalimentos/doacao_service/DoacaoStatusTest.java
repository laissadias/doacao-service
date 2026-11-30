package com.bancoalimentos.doacao_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DoacaoStatusTest {

    @Test
    void novaDoacaoNasceDisponivel() {
        Doacao doacao = new Doacao("Arroz", "Maria", 10.5, 3);

        assertEquals(StatusDoacao.DISPONIVEL, doacao.getStatus());
    }

    @Test
    void reservarMudaStatusParaReservada() {
        Doacao doacao = new Doacao("Arroz", "Maria", 10.5, 3);

        doacao.reservar();

        assertEquals(StatusDoacao.RESERVADA, doacao.getStatus());
    }

    @Test
    void naoReservaDoacaoJaReservada() {
        Doacao doacao = new Doacao("Arroz", "Maria", 10.5, 3);
        doacao.reservar();

        assertThrows(RegraDeNegocioException.class, doacao::reservar);
    }

    @Test
    void naoReservaDoacaoVencida() {
        Doacao doacao = new Doacao("Arroz", "Maria", 10.5, 0);

        assertThrows(RegraDeNegocioException.class, doacao::reservar);
        assertEquals(StatusDoacao.DISPONIVEL, doacao.getStatus());
    }

    @Test
    void entregarExigeReserva() {
        Doacao doacao = new Doacao("Arroz", "Maria", 10.5, 3);

        assertThrows(RegraDeNegocioException.class, doacao::entregar);
    }

    @Test
    void entregaDoacaoReservada() {
        Doacao doacao = new Doacao("Arroz", "Maria", 10.5, 3);
        doacao.reservar();

        doacao.entregar();

        assertEquals(StatusDoacao.ENTREGUE, doacao.getStatus());
    }
}