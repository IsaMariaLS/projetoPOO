package sistema_gerenciamento_de_equipamentos_ti;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.io.File;
import java.util.Collection;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class SistemaInventarioTest {

    private Inventario inventario;

    @BeforeEach
    void setUp() {
        inventario = new SistemaInventario(true);
    }

    @Test
    void testaCadastroEPesquisaPorPatrimonio() throws Exception {
        Equipamento notebook = new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron");
        inventario.cadastrarEquipamento(notebook);

        Equipamento encontrado = inventario.pesquisarEquipamento("001");

        assertNotNull(encontrado);
        assertEquals("Notebook Dell", encontrado.getNome());
        assertEquals(Categoria.NOTEBOOK, encontrado.getCategoria());
    }

    @Test
    void testaCadastroDuplicadoLancaExcecao() throws Exception {
        Equipamento notebook = new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron");
        inventario.cadastrarEquipamento(notebook);

        Equipamento duplicado = new Equipamento("001", "Outro Notebook", Categoria.NOTEBOOK, "HP", "Pavilion");
        assertThrows(EquipamentoJaExisteException.class,
                () -> inventario.cadastrarEquipamento(duplicado));
    }

    @Test
    void testaPesquisarEquipamentoInexistenteLancaExcecao() {
        assertThrows(EquipamentoInexistenteException.class,
                () -> inventario.pesquisarEquipamento("999"));
    }

    @Test
    void testaRemocaoDeEquipamento() throws Exception {
        Equipamento monitor = new Equipamento("002", "Monitor Samsung", Categoria.MONITOR, "Samsung", "Odyssey");
        inventario.cadastrarEquipamento(monitor);

        inventario.removerEquipamento("002");

        assertThrows(EquipamentoInexistenteException.class,
                () -> inventario.pesquisarEquipamento("002"));
    }

    @Test
    void testaRemocaoDeEquipamentoInexistenteLancaExcecao() {
        assertThrows(EquipamentoInexistenteException.class,
                () -> inventario.removerEquipamento("999"));
    }

    @Test
    void testaListarEquipamentos() throws Exception {
        inventario.cadastrarEquipamento(new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));
        inventario.cadastrarEquipamento(new Equipamento("002", "Monitor Samsung", Categoria.MONITOR, "Samsung", "Odyssey"));

        Collection<Equipamento> lista = inventario.listarEquipamentos();

        assertEquals(2, lista.size());
    }

    @Test
    void testaContarEquipamentos() throws Exception {
        inventario.cadastrarEquipamento(new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));
        inventario.cadastrarEquipamento(new Equipamento("002", "Monitor Samsung", Categoria.MONITOR, "Samsung", "Odyssey"));

        assertEquals(2, inventario.contarEquipamentos());
    }

    @Test
    void testaPesquisarPorCategoria() throws Exception {
        inventario.cadastrarEquipamento(new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));
        inventario.cadastrarEquipamento(new Equipamento("002", "Monitor Samsung", Categoria.MONITOR, "Samsung", "Odyssey"));
        inventario.cadastrarEquipamento(new Equipamento("003", "Notebook HP", Categoria.NOTEBOOK, "HP", "Pavilion"));

        Collection<Equipamento> notebooks = inventario.pesquisarPorCategoria(Categoria.NOTEBOOK);

        assertEquals(2, notebooks.size());
    }

    @Test
    void testaPesquisarPorMarca() throws Exception {
        inventario.cadastrarEquipamento(new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));
        inventario.cadastrarEquipamento(new Equipamento("002", "Monitor Dell", Categoria.MONITOR, "Dell", "UltraSharp"));
        inventario.cadastrarEquipamento(new Equipamento("003", "Mouse Logitech", Categoria.MOUSE, "Logitech", "G203"));

        Collection<Equipamento> dellEquipamentos = inventario.pesquisarPorMarca("Dell");

        assertEquals(2, dellEquipamentos.size());
    }

    @Test
    void testaPesquisarPorStatus() throws Exception {
        inventario.cadastrarEquipamento(new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));
        inventario.cadastrarEquipamento(new Equipamento("002", "Monitor Samsung", Categoria.MONITOR, "Samsung", "Odyssey"));

        Collection<Equipamento> disponiveis = inventario.pesquisarPorStatus(StatusEquipamento.DISPONIVEL);

        assertEquals(2, disponiveis.size());
    }

    @Test
    void testaAtualizarStatus() throws Exception {
        inventario.cadastrarEquipamento(new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));

        inventario.atualizarStatus("001", StatusEquipamento.MANUTENCAO);

        Equipamento equipamento = inventario.pesquisarEquipamento("001");
        assertEquals(StatusEquipamento.MANUTENCAO, equipamento.getStatus());
    }

    @Test
    void testaEmprestarEquipamento() throws Exception {
        inventario.cadastrarEquipamento(new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));

        inventario.emprestarEquipamento("001", "João", "TI");

        Equipamento equipamento = inventario.pesquisarEquipamento("001");
        assertEquals(StatusEquipamento.EM_USO, equipamento.getStatus());
        assertEquals("João", equipamento.getResponsavel());
        assertEquals("TI", equipamento.getSetor());
    }

    @Test
    void testaDevolverEquipamento() throws Exception {
        inventario.cadastrarEquipamento(new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));
        inventario.emprestarEquipamento("001", "João", "TI");

        inventario.devolverEquipamento("001");

        Equipamento equipamento = inventario.pesquisarEquipamento("001");
        assertEquals(StatusEquipamento.DISPONIVEL, equipamento.getStatus());
        assertNull(equipamento.getResponsavel());
        assertNull(equipamento.getSetor());
    }

    @Test
    void testaContarPorStatus() throws Exception {
        inventario.cadastrarEquipamento(new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));
        inventario.cadastrarEquipamento(new Equipamento("002", "Monitor Samsung", Categoria.MONITOR, "Samsung", "Odyssey"));
        inventario.emprestarEquipamento("001", "João", "TI");

        Map<StatusEquipamento, Long> contagem = inventario.contarPorStatus();

        assertEquals(1L, contagem.get(StatusEquipamento.EM_USO));
        assertEquals(1L, contagem.get(StatusEquipamento.DISPONIVEL));
    }

    @Test
    void testaSalvarERecuperarDados() throws Exception {
        SistemaInventario sistemaOriginal = new SistemaInventario(true);
        sistemaOriginal.cadastrarEquipamento(
                new Equipamento("001", "Notebook Dell", Categoria.NOTEBOOK, "Dell", "Inspiron"));

        sistemaOriginal.salvarDados();

        SistemaInventario sistemaRecuperado = new SistemaInventario();
        Equipamento recuperado = sistemaRecuperado.pesquisarEquipamento("001");

        assertNotNull(recuperado);
        assertEquals("Notebook Dell", recuperado.getNome());

        new File("equipamentos.dat").delete();
    }
}