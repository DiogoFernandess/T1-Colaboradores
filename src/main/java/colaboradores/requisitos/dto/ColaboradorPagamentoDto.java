package colaboradores.requisitos.dto;

import colaboradores.requisitos.entity.TipoColaborador;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ColaboradorPagamentoDto {

    private String matricula;

    private String nome;

    private TipoColaborador tipoColaborador;

    private BigDecimal salario;

    private BigDecimal adicional;

    private BigDecimal total;

}
