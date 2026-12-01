package br.com.globrito.biocatalogo.repository;

import java.util.List;

/** Persistência do relacionamento N..N entre estudos e sequências. */
public interface VinculoRepository {

    /** Cria o vínculo. Repetir a operação não gera duplicidade. */
    void vincular(String estudoId, String sequenciaId);

    /** Remove o vínculo e informa se ele existia. */
    boolean desvincular(String estudoId, String sequenciaId);

    List<String> listarSequenciaIds(String estudoId);

    /** Usado quando uma sequência é excluída, para não restarem referências a ela. */
    void removerSequenciaDeTodos(String sequenciaId);
}
