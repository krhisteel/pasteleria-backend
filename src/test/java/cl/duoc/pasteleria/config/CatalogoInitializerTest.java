package cl.duoc.pasteleria.config;

import cl.duoc.pasteleria.entity.Categoria;
import cl.duoc.pasteleria.entity.Producto;
import cl.duoc.pasteleria.repository.CategoriaRepository;
import cl.duoc.pasteleria.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogoInitializerTest {

    @Mock CategoriaRepository categoriaRepository;
    @Mock ProductoRepository productoRepository;
    @InjectMocks CatalogoInitializer inicializador;

    private void activar(boolean activo) {
        ReflectionTestUtils.setField(inicializador, "cargarCatalogo", activo);
    }

    @Test
    void conLaTiendaVaciaCarga8CategoriasY16Productos() {
        activar(true);
        when(productoRepository.count()).thenReturn(0L);
        when(categoriaRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(categoriaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        inicializador.run();

        verify(categoriaRepository, times(8)).save(any(Categoria.class));
        ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
        verify(productoRepository, times(16)).save(captor.capture());

        List<Producto> productos = captor.getAllValues();
        Producto frutas = productos.stream().filter(p -> p.getCodigo().equals("TC002")).findFirst().orElseThrow();
        assertEquals(new BigDecimal("50000"), frutas.getPrecio());
        assertEquals(new BigDecimal("15"), frutas.getDescuento());
        assertEquals("/images/productos/TC002.jpg", frutas.getImagenUrl());
        assertEquals("Tortas Cuadradas", frutas.getCategoria().getNombre());
        assertEquals(16, productos.stream().map(Producto::getCodigo).distinct().count());
    }

    @Test
    void reutilizaUnaCategoriaQueYaExiste() {
        activar(true);
        when(productoRepository.count()).thenReturn(0L);
        when(categoriaRepository.findByNombreIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(categoriaRepository.findByNombreIgnoreCase("Tortas Cuadradas"))
                .thenReturn(Optional.of(Categoria.builder().id(1L).nombre("Tortas Cuadradas").build()));
        when(categoriaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        inicializador.run();

        verify(categoriaRepository, times(7)).save(any(Categoria.class));
    }

    @Test
    void siYaHayProductosNoTocaNada() {
        activar(true);
        when(productoRepository.count()).thenReturn(3L);

        inicializador.run();

        verify(productoRepository, never()).save(any());
        verifyNoInteractions(categoriaRepository);
    }

    @Test
    void desactivadoConDemoCatalogoFalseNoCargaNada() {
        activar(false);

        inicializador.run();

        verifyNoInteractions(productoRepository, categoriaRepository);
    }
}
