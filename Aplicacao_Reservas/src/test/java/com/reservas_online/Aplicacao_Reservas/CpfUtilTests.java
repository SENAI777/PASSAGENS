package com.reservas_online.Aplicacao_Reservas;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.reservas_online.Aplicacao_Reservas.util.CpfUtil;

class CpfUtilTests {

    @Test
    void deveAceitarCpfValido() {
        assertTrue(CpfUtil.isValid("529.982.247-25"));
    }

    @Test
    void deveRejeitarCpfInvalidoOuComDigitosRepetidos() {
        assertFalse(CpfUtil.isValid("52998224724"));
        assertFalse(CpfUtil.isValid("111.111.111-11"));
        assertFalse(CpfUtil.isValid("123"));
    }
}
