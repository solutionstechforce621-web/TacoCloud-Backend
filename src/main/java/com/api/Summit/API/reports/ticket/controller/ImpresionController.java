package com.api.Summit.API.reports.ticket.controller;

import com.api.Summit.API.config.app.PrinterConfig;
import com.api.Summit.API.reports.ticket.service.ThermalPrintService;
import com.api.Summit.API.service.interfaces.PedidoVentaService;
import com.api.Summit.API.view.dto.PedidoVentaDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/impresion")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ImpresionController {
    private final PrinterConfig printerConfig;
    private final PedidoVentaService pedidoVentaService;
    private final ThermalPrintService thermalPrintService;

    /**
     * Imprimir ticket de cocina
     */
    @PostMapping("/pedidos/{pedidoId}/negocio/{negocioId}/ticket-cocina")
    public ResponseEntity<String> imprimirTicketCocina(
            @PathVariable Long pedidoId,
            @PathVariable Long negocioId,
            @RequestParam String printerName) {

        try {
            PedidoVentaDTO pedido = pedidoVentaService.findByIdAndNegocioId(pedidoId, negocioId);
            thermalPrintService.printKitchenTicket(pedido, printerName);

            return ResponseEntity.ok("Ticket de cocina impreso correctamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al imprimir: " + e.getMessage());
        }
    }




    /**
     * Imprimir ticket de cliente
     */
    @PostMapping("/pedidos/{pedidoId}/negocio/{negocioId}/ticket-cliente")
    public ResponseEntity<String> imprimirTicketCliente(
            @PathVariable Long pedidoId,
            @PathVariable Long negocioId,
            @RequestParam(required = false) String printerName) {

        try {
            PedidoVentaDTO pedido = pedidoVentaService.findByIdAndNegocioId(pedidoId, negocioId);

            imprimir(
                    p -> thermalPrintService.printCustomerTicket(pedido, p),
                    () -> thermalPrintService.printCustomerTicket(pedido),
                    printerName
            );

            return ResponseEntity.ok("Ticket de cliente impreso correctamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al imprimir: " + e.getMessage());
        }
    }


    /**
     * Imprimir ambos tickets
     */
    @PostMapping("/pedidos/{pedidoId}/negocio/{negocioId}/tickets")
    public ResponseEntity<String> imprimirAmbosTickets(
            @PathVariable Long pedidoId,
            @PathVariable Long negocioId,
            @RequestParam(required = false) String printerName) {

        try {
            PedidoVentaDTO pedido = pedidoVentaService.findByIdAndNegocioId(pedidoId, negocioId);

            imprimir(
                    p -> {
                        thermalPrintService.printKitchenTicket(pedido, p);
                        sleep();
                        thermalPrintService.printCustomerTicket(pedido, p);
                    },
                    () -> {
                        thermalPrintService.printKitchenTicket(pedido);
                        sleep();
                        thermalPrintService.printCustomerTicket(pedido);
                    },
                    printerName
            );

            return ResponseEntity.ok("Ambos tickets impresos correctamente");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al imprimir: " + e.getMessage());
        }
    }

    private void sleep() {
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
    }


    /**
     * Listar impresoras disponibles
     */
    @GetMapping("/printers")
    public ResponseEntity<List<String>> listarImpresoras() {
        try {
            PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
            List<String> printerNames = Arrays.stream(printServices)
                    .map(PrintService::getName)
                    .collect(Collectors.toList());

            // Agregar la predeterminada
            PrintService defaultPrinter = PrintServiceLookup.lookupDefaultPrintService();
            if (defaultPrinter != null) {
                printerNames.add(0, "PREDETERMINADA: " + defaultPrinter.getName());
            }

            return ResponseEntity.ok(printerNames);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // metodo para imprimir
    private void imprimir(
            Consumer<String> printWithName,
            Runnable printDefault,
            String printerName) {

        if ((printerName == null || printerName.isEmpty()) && printerConfig.isUseDefault()) {
            printDefault.run();
        } else {
            String printerToUse = (printerName != null && !printerName.isEmpty())
                    ? printerName
                    : printerConfig.getDefaultName();
            printWithName.accept(printerToUse);
        }
    }

}
