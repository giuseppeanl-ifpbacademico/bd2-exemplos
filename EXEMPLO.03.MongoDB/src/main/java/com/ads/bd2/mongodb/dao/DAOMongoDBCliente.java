package com.ads.bd2.mongodb.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.bson.types.ObjectId;

import com.ads.bd2.mongodb.modelo.Cliente;
import com.mongodb.MongoException;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

public class DAOMongoDBCliente {
    private final MongoCollection<Cliente> clientes;

    /**
     * Seleciona a coleção {@code clientes} usando o cliente compartilhado da aplicação.
     */
    public DAOMongoDBCliente() {
        MongoDatabase database = MongoUtils.getClient().getDatabase(MongoUtils.DATABASE_NAME);
        clientes = database.getCollection("clientes", Cliente.class);
    }

    /**
     * Busca no MongoDB o cliente com o ID informado.
     *
     * @param id identificador do cliente
     * @return o cliente encontrado ou {@code null} se não existir
     */
    public Cliente findOne(ObjectId id) {
        return clientes.find(Filters.eq("_id", Objects.requireNonNull(id))).first();
    }

    /**
     * Busca todos os clientes armazenados no MongoDB.
     *
     * @return a lista de clientes, vazia se a coleção não contiver documentos
     */
    public List<Cliente> findAll() {
        return clientes.find().into(new ArrayList<>());
    }

    /**
     * Insere o cliente no MongoDB e devolve a mesma instância em caso de sucesso.
     * Se o cliente não tiver ID, o driver gera um. Um ID informado que ainda
     * não exista é usado na inserção; se já estiver em uso, a inserção é
     * rejeitada e este método retorna {@code null}.
     *
     * @param cliente cliente a inserir
     * @return o cliente inserido ou {@code null} se a inserção falhar
     */
    public Cliente insertOne(Cliente cliente) {
        Objects.requireNonNull(cliente);
        try {
            clientes.insertOne(cliente);
            return cliente;
        } catch (MongoException e) {
            return null;
        }
    }

    /**
     * Remove do MongoDB o cliente com o ID informado.
     *
     * @param id identificador do cliente a remover
     * @return o cliente removido ou {@code null} se não existir ou a remoção falhar
     */
    public Cliente deleteOne(ObjectId id) {
        Objects.requireNonNull(id);
        try {
            return clientes.findOneAndDelete(Filters.eq("_id", id));
        } catch (MongoException e) {
            return null;
        }
    }

    /**
     * Atualiza no MongoDB os dados do cliente identificado por {@code id}.
     * O ID do objeto {@code cliente} é ignorado: somente o documento cujo ID
     * corresponde ao parâmetro {@code id} é alterado. Se esse ID não existir,
     * nenhum documento é modificado e o método retorna {@code null}.
     *
     * @param id identificador do cliente a atualizar
     * @param cliente dados que substituirão os campos do cliente
     * @return o cliente atualizado ou {@code null} se não existir ou a atualização falhar
     */
    public Cliente updateOne(ObjectId id, Cliente cliente) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(cliente);

        try {
            return clientes.findOneAndUpdate(
                    Filters.eq("_id", id),
                    Updates.combine(
                            Updates.set("nome", cliente.getNome()),
                            Updates.set("email", cliente.getEmail()),
                            Updates.set("telefone", cliente.getTelefone()),
                            Updates.set("dataCadastro", cliente.getDataCadastro())),
                    new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER));
        } catch (MongoException e) {
            return null;
        }
    }

}