package com.ads.bd2.cassandra.dao;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.ads.bd2.cassandra.modelo.Cliente;
import com.datastax.oss.driver.api.core.CqlSession;
import com.datastax.oss.driver.api.core.cql.PreparedStatement;
import com.datastax.oss.driver.api.core.cql.Row;

public class DAOCassandraCliente {
    private static final String TABLE = CassandraUtils.KEYSPACE_NAME + ".clientes";

    private final CqlSession session;
    private final PreparedStatement findOneStatement;
    private final PreparedStatement findAllStatement;
    private final PreparedStatement insertStatement;
    private final PreparedStatement deleteStatement;
    private final PreparedStatement updateStatement;

    /**
     * Usa a sessão compartilhada, garante o keyspace e a tabela de clientes e
     * prepara as consultas CQL do DAO.
     */
    public DAOCassandraCliente() {
        session = CassandraUtils.getSession();      
        session.execute("CREATE TABLE IF NOT EXISTS " + TABLE
                + " (id_cliente uuid, nome text, email text, telefone text, data_cadastro timestamp,"
                + " PRIMARY KEY (id_cliente))");

        findOneStatement = session.prepare(
                "SELECT id_cliente, nome, email, telefone, data_cadastro FROM " + TABLE
                        + " WHERE id_cliente = ?");
        findAllStatement = session.prepare(
                "SELECT id_cliente, nome, email, telefone, data_cadastro FROM " + TABLE);
        insertStatement = session.prepare(
                "INSERT INTO " + TABLE
                        + " (id_cliente, nome, email, telefone, data_cadastro) VALUES (?, ?, ?, ?, ?) IF NOT EXISTS");
        deleteStatement = session.prepare("DELETE FROM " + TABLE + " WHERE id_cliente = ? IF EXISTS");
        updateStatement = session.prepare(
                "UPDATE " + TABLE
                        + " SET nome = ?, email = ?, telefone = ?, data_cadastro = ?"
                        + " WHERE id_cliente = ? IF EXISTS");
    }

    /**
     * Busca no Cassandra o cliente com o ID informado.
     *
     * @param idCliente identificador do cliente
     * @return o cliente encontrado ou {@code null} se não existir
     */
    public Cliente findOne(UUID idCliente) {
        Objects.requireNonNull(idCliente);
        Row row = session.execute(findOneStatement.bind(idCliente)).one();
        return row == null ? null : toCliente(row);
    }

    /**
     * Busca todos os clientes armazenados no Cassandra.
     *
     * @return a lista de clientes, vazia se a tabela não contiver registros
     */
    public List<Cliente> findAll() {
        List<Cliente> result = new ArrayList<>();
        for (Row row : session.execute(findAllStatement.bind())) {
            result.add(toCliente(row));
        }
        return result;
    }

    /**
     * Insere um cliente, gerando um UUID na aplicação quando necessário.
     *
     * @param cliente cliente a inserir
     * @return o cliente inserido ou {@code null} se o ID já existir
     */
    public Cliente insertOne(Cliente cliente) {
        Objects.requireNonNull(cliente);
        if (cliente.getIdCliente() == null) {
            cliente.setIdCliente(UUID.randomUUID());
        }

        boolean inserted = session.execute(insertStatement.bind(
                cliente.getIdCliente(),
                cliente.getNome(),
                cliente.getEmail(),
                cliente.getTelefone(),
                CassandraUtils.toInstant(cliente.getDataCadastro()))).wasApplied();
        return inserted ? cliente : null;
    }

    /**
     * Remove do Cassandra o cliente com o ID informado.
     *
     * @param idCliente identificador do cliente a remover
     * @return o cliente removido ou {@code null} se não existir
     */
    public Cliente deleteOne(UUID idCliente) {
        Objects.requireNonNull(idCliente);
        Cliente cliente = findOne(idCliente);
        if (cliente == null) {
            return null;
        }

        boolean deleted = session.execute(deleteStatement.bind(idCliente)).wasApplied();
        return deleted ? cliente : null;
    }

    /**
     * Atualiza os dados do cliente identificado por {@code id}.
     *
     * @param idCliente identificador do cliente a atualizar
     * @param cliente dados atualizados
     * @return o cliente atualizado ou {@code null} se não existir
     */
    public Cliente updateOne(UUID idCliente, Cliente cliente) {
        Objects.requireNonNull(idCliente);
        Objects.requireNonNull(cliente);

         if (!idCliente.equals(cliente.getIdCliente())) {
            throw new IllegalArgumentException("O cliente não pode ser alterado.");
        }

        boolean updated = session.execute(updateStatement.bind(
                cliente.getNome(),
                cliente.getEmail(),
                cliente.getTelefone(),
                CassandraUtils.toInstant(cliente.getDataCadastro()),
                idCliente)).wasApplied();
        
        return updated ? cliente : null;
    }

    /**
     * Converte uma linha da tabela Cassandra para o modelo {@link Cliente}.
     *
     * @param row linha retornada por uma consulta Cassandra
     * @return o cliente representado pela linha
     */
    private static Cliente toCliente(Row row) {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(row.getUuid("id_cliente"));
        cliente.setNome(row.getString("nome"));
        cliente.setEmail(row.getString("email"));
        cliente.setTelefone(row.getString("telefone"));
        Instant dataCadastro = row.getInstant("data_cadastro");
        if (dataCadastro != null) {
            cliente.setDataCadastro(Date.from(dataCadastro));
        }
        return cliente;
    }
}
