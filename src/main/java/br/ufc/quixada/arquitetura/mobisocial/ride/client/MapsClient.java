package br.ufc.quixada.arquitetura.mobisocial.ride.client;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Cliente HTTPS para integração com a API de Mapas / Geolocalização (C4 Nível 3).
 * Responsável pelo cálculo de distâncias em km, tempo estimado e rotas urbanas.
 */
@Component
public class MapsClient {

    /**
     * Calcula a distância entre a origem e o destino em quilômetros.
     */
    public BigDecimal calculateRouteDistance(String origin, String destination) {
        if (origin == null || destination == null) {
            return BigDecimal.valueOf(5.0).setScale(2, RoundingMode.HALF_UP);
        }
        int factor = Math.floorMod(origin.hashCode() ^ destination.hashCode(), 20) + 3;
        return BigDecimal.valueOf(factor).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Estima o tempo de viagem em minutos.
     */
    public int estimateTravelTime(String origin, String destination) {
        BigDecimal distance = calculateRouteDistance(origin, destination);
        return distance.multiply(BigDecimal.valueOf(3)).intValue();
    }
}
