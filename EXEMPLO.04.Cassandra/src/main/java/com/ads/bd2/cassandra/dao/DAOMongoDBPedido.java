package com.ads.bd2.cassandra.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import com.ads.bd2.cassandra.modelo.Pedido;
import com.mongodb.MongoException;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.result.DeleteResult;

public class DAOMongoDBPedido {
    private final MongoCollection<Pedido> pedidos;

    /**
     * Seleciona a coleção {@code pedidos} usando o cliente compartilhado da aplicação
     * e garante os índices necessários para as buscas:
     * o índice composto {@code idCliente, status} otimiza buscas somente pelo
     * primeiro campo ou por ambos; o índice simples {@code status} é mantido
     * para otimizar buscas somente por status, pois o composto não atende essa
     * consulta de forma eficiente.
     */
    public DAOMongoDBPedido() {
        MongoDatabase database = MongoUtils.getClient().getDatabase(MongoUtils.DATABASE_NAME);
        pedidos = database.getCollection("pedidos", Pedido.class);
        pedidos.createIndex(Indexes.ascending("idCliente", "status"));
        pedidos.createIndex(Indexes.ascending("status"));
    }

    /**
     * Busca no MongoDB o pedido com o ID informado.
     *
     * @param id identificador do pedido
     * @return o pedido encontrado ou {@code null} se não existir
     */
    public Pedido findOne(ObjectId id) {
        return pedidos.find(Filters.eq("_id", Objects.requireNonNull(id))).first();
    }

    /**
     * Busca todos os pedidos armazenados no MongoDB.
     *
     * @return a lista de pedidos, vazia se a coleção não contiver documentos
     */
    public List<Pedido> findAll() {
        return pedidos.find().into(new ArrayList<>());
    }

    /**
     * Busca pedidos no MongoDB, filtrando pelo ID do cliente, pelo status ou
     * por ambos. Com os dois parâmetros informados, a consulta pode aproveitar
     * o índice composto; com apenas o status, pode aproveitar o índice simples.
     *
     * @param idCliente ID do cliente para filtrar, ou {@code null} para ignorar
     * @param status status para filtrar, ou {@code null} para ignorar
     * @return a lista de pedidos encontrados, vazia se nenhum corresponder
     * @throws IllegalArgumentException se ambos os parâmetros forem {@code null}
     */
    public List<Pedido> find(UUID idCliente, String status) {
        if (idCliente == null && status == null) {
            throw new IllegalArgumentException("Informe o ID do cliente, o status ou ambos.");
        }

        Bson filtro;
        if (idCliente != null && status != null) {
            filtro = Filters.and(
                    Filters.eq("idCliente", idCliente),
                    Filters.eq("status", status));
        } else if (idCliente != null) {
            filtro = Filters.eq("idCliente", idCliente);
        } else {
            filtro = Filters.eq("status", status);
        }

        return pedidos.find(filtro).into(new ArrayList<>());
    }

    /**
     * Insere o pedido no MongoDB e devolve a mesma instância em caso de sucesso.
     * Se o pedido não tiver ID, o driver gera um. Um ID informado que ainda
     * não exista é usado na inserção; se já estiver em uso, a inserção é
     * rejeitada e este método retorna {@code null}.
     *
     * @param pedido pedido a inserir
     * @return o pedido inserido ou {@code null} se a inserção falhar
     */
    public Pedido insertOne(Pedido pedido) {
        Objects.requireNonNull(pedido);
        try {
            pedidos.insertOne(pedido);
            return pedido;
        } catch (MongoException e) {
            return null;
        }
    }

    /**
     * Remove do MongoDB o pedido com o ID informado.
     *
     * @param id identificador do pedido a remover
     * @return o pedido removido ou {@code null} se não existir ou a remoção falhar
     */
    public Pedido deleteOne(ObjectId id) {
        Objects.requireNonNull(id);
        try {
            return pedidos.findOneAndDelete(Filters.eq("_id", id));
        } catch (MongoException e) {
            return null;
        }
    }

    /**
     * Remove do MongoDB todos os pedidos associados ao ID do cliente informado.
     *
     * @param idCliente identificador do cliente cujos pedidos serão removidos
     * @return quantidade de pedidos removidos (zero se nenhum corresponder) ou
     *         {@code null} se a remoção falhar
     */
    public Long deleteMany(UUID idCliente) {
        Objects.requireNonNull(idCliente);
        try {
            DeleteResult resultado = pedidos.deleteMany(Filters.eq("idCliente", idCliente));
            return resultado.wasAcknowledged() ? resultado.getDeletedCount() : null;
        } catch (MongoException e) {
            return null;
        }
    }

    /**
     * Atualiza no MongoDB os dados do pedido identificado por {@code id}.
     * O ID do objeto {@code pedido} é ignorado: somente o documento cujo ID
     * corresponde ao parâmetro {@code id} é alterado. Se esse ID não existir,
     * nenhum documento é modificado e o método retorna {@code null}.
     *
     * @param id identificador do pedido a atualizar
     * @param pedido dados que substituirão os campos do pedido
     * @return o pedido atualizado ou {@code null} se não existir ou a atualização falhar
     */
    public Pedido updateOne(ObjectId id, Pedido pedido) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(pedido);

        try {
            return pedidos.findOneAndUpdate(
                    Filters.eq("_id", id),
                    Updates.combine(
                            Updates.set("idCliente", pedido.getIdCliente()),
                            Updates.set("dataPedido", pedido.getDataPedido()),
                            Updates.set("valorTotal", pedido.getValorTotal()),
                            Updates.set("status", pedido.getStatus())),
                    new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER));
        } catch (MongoException e) {
            return null;
        }
    }

}
