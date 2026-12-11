package cl.duoc.pasteleria.service;

import cl.duoc.pasteleria.entity.Categoria;
import cl.duoc.pasteleria.entity.Producto;
import cl.duoc.pasteleria.exception.ConflictoException;
import cl.duoc.pasteleria.exception.RecursoNoEncontradoException;
import cl.duoc.pasteleria.repository.CategoriaRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock ProductoRepository productoRepository;
    @Mock CategoriaRepository categoriaRepository;
    @InjectMocks ProductoService productoService;

    private Producto torta(String codigo) {
        return Producto.builder().codigo(codigo).nombre("Torta de Chocolate")
                .precio(new BigDecimal("45000")).stock(10)
                .categoria(Categoria.builder().id(1L).nombre("Tortas").build()).build();
    }

    @Test
    void creaProductoConCodigoEnMayusculas() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(Categoria.builder().id(1L).nombre("Tortas").build()));
        when(productoRepository.existsByCodigoIgnoreCase("TC001")).thenReturn(false);
        when(productoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Producto creado = productoService.crear(torta(" tc001 "));

        assertEquals("TC001", creado.getCodigo());
        assertTrue(creado.getActivo());
    }

    @Test
    void codigoRepetidoAlCrearRespondeConflicto() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(Categoria.builder().id(1L).nombre("Tortas").build()));
        when(productoRepository.existsByCodigoIgnoreCase("TC001")).thenReturn(true);

        ConflictoException e = assertThrows(ConflictoException.class, () -> productoService.crear(torta("TC001")));

        assertTrue(e.getMessage().contains("TC001"));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void codigoDeOtroProductoAlEditarRespondeConflicto() {
        when(productoRepository.findById(5L)).thenReturn(Optional.of(torta("TC002")));
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(Categoria.builder().id(1L).nombre("Tortas").build()));
        when(productoRepository.existsByCodigoIgnoreCaseAndIdNot("TC001", 5L)).thenReturn(true);

        assertThrows(ConflictoException.class, () -> productoService.actualizar(5L, torta("TC001")));
        verify(productoRepository, never()).save(any());
    }

    @Test
    void productoInexistenteRespondeNoEncontrado() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> productoService.buscarPorId(99L));
    }
}
