package colaboradores.requisitos.service;

import colaboradores.requisitos.entity.Colaborador;
import colaboradores.requisitos.exception.ConflictException;
import colaboradores.requisitos.exception.RegraNegocioException;
import colaboradores.requisitos.exception.ResourceNotFoundException;
import colaboradores.requisitos.exception.ValorInvalidoException;
import colaboradores.requisitos.repository.ColaboradorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ColaboradorService {

    @Autowired
    ColaboradorRepository colaboradoresRepository;

    public List<Colaborador> getAllColaboradores (){

        return colaboradoresRepository.findAll();
    }

    public Colaborador findColaboradorByMatricula(String matricula){

        return colaboradoresRepository.findByMatricula(matricula)
                    .orElseThrow(
                            ()-> new ResourceNotFoundException("Matricula not found " + matricula)
                    );
        }

    public Colaborador cadastroColaborador(Colaborador colaborador){

        matriculaExist(colaborador.getMatricula());

        if (colaborador.getNome() == null || colaborador.getNome().isBlank()) {
            throw new RegraNegocioException("Nome do colaborador é obrigatório");
        }

        if (colaborador.getSalario() == null || colaborador.getSalario().compareTo(BigDecimal.ZERO) <0){
            throw new ValorInvalidoException("Salário não pode ser menor que zero");
        }

        return colaboradoresRepository.save(colaborador);
    }

    public void matriculaExist(String matricula){
        try {
            boolean exite = verifyMatriculaExist(matricula);
            if (exite) {
                throw new ConflictException("Matricula já cadastrada" + matricula);
            }
        } catch (ConflictException e){
            throw new ConflictException("Matricula já cadastrada" + e.getCause());
        }
    }

    public void matriculaNoExist(String matricula){
        try {
            boolean exite = verifyMatriculaExist(matricula);
            if (!exite){
                throw new ConflictException("Matricula não cadastrada" + matricula);
            }
        } catch (ConflictException e){
            throw new ConflictException("Matricula não cadastrada" + matricula);
        }
    }


    public boolean verifyMatriculaExist(String matricula){
        return colaboradoresRepository.existsByMatricula(matricula);
    }

    public void deleteColaboradorByMatricula(String matricula){
        if (!verifyMatriculaExist(matricula)) {
            throw new ResourceNotFoundException("Matricula not found " + matricula);
        }
        colaboradoresRepository.deleteByMatricula(matricula);
    }

    public Colaborador alterarColaborador(String matricula, Colaborador dados){
        Colaborador existe = findColaboradorByMatricula(matricula);
        existe.setNome(dados.getNome());
        existe.setSalario(dados.getSalario());
        return colaboradoresRepository.save(existe);
    }
}

