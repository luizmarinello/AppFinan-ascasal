package com.financecouples.common;

/**
 * Contexto de um recurso financeiro — o eixo da privacidade.
 *
 * <ul>
 *   <li>{@code PERSONAL}: pertence a um usuário; só ele acessa.</li>
 *   <li>{@code SHARED}: pertence a uma relação; os membros ativos acessam.</li>
 * </ul>
 */
public enum Context {
    PERSONAL,
    SHARED
}
