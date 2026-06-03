package dev.jonas.readysys.service;

import dev.jonas.readysys.domain.Aluno;
import dev.jonas.readysys.dto.AlunoFiltroRequest;
import dev.jonas.readysys.dto.AlunoRequest;
import dev.jonas.readysys.dto.AlunoResponse;
import dev.jonas.readysys.exception.RegraNegocioException;
import dev.jonas.readysys.repository.AlunoRepository;
import dev.jonas.readysys.specification.AlunoSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class AlunoService {
    public AlunoRepository alunoRepository;
    //Injeção de dependência explicita
    public AlunoService(AlunoRepository alunoRepository) {
        this.alunoRepository = alunoRepository;
    }
    //Cadastro do aluno
    public AlunoResponse cadastrar(AlunoRequest request) {
        //Valida se existe no DB
        if (request.email() != null && alunoRepository.existsByEmail(request.email())) {
            throw new RegraNegocioException("Já existe um aluno cadastrado com esse email.");
        }
        //Se não existe, cria o aluno
        Aluno aluno = request.toEntity();
        Aluno alunoSalvo = alunoRepository.save(aluno);
        return AlunoResponse.fromEntity(alunoSalvo);
    }

    //Listar todos os alunos que estão no DB
    public Page<AlunoResponse> listar(AlunoFiltroRequest filtro, Pageable pageable) {
        return alunoRepository.findAll(AlunoSpecification.comFiltros(filtro), pageable).map(AlunoResponse::fromEntity);
    }

    //Buscar um aluno específico pelo ID
    public AlunoResponse buscarPorId(Long id) {
        Aluno aluno = buscarEntidadePorId(id);
        return AlunoResponse.fromEntity(aluno);
    }

    //Atualizar o aluno, buscando pelo ID
    public AlunoResponse atualizar(Long id, AlunoRequest request) {
        Aluno aluno = buscarEntidadePorId(id);
        request.preencher(aluno);
        Aluno alunoAtualizado = alunoRepository.save(aluno);
        return AlunoResponse.fromEntity(alunoAtualizado);
    }

    //Excluir o aluno, buscando pelo ID
    public void excluir(Long id) {
        Aluno aluno = buscarEntidadePorId(id);
        alunoRepository.delete(aluno);
    }

    //Valida por ID se o aluno existe no DB
    private Aluno buscarEntidadePorId(Long id) {
        return alunoRepository.findById(id).orElseThrow(() -> new RegraNegocioException("Aluno não encontrado"));
    }

}
