package caixa.resource;

import caixa.dto.SimulacaoEntradaDTO;
import caixa.dto.SimulacaoResponseDTO;
import caixa.service.SimulacaoService;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/simulacao")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SimulacaoResource {

    private final SimulacaoService simulacaoService;

    public SimulacaoResource(SimulacaoService simulacaoService) {
        this.simulacaoService = simulacaoService;
    }

    @POST
    @Path("simula-financiamento")
    public Response simulaFinanciamento(@Valid SimulacaoEntradaDTO entradaDTO) {

        simulacaoService.criaSimulacao(entradaDTO);
        return Response.status(Response.Status.CREATED).build();
    }

    @GET
    @Path("simulacao-consulta/{id}")
    public Response consultaSimulacaoPorId(@PathParam("id") Long id) {

        SimulacaoResponseDTO simulacao = simulacaoService.consultaPorId(id);

        return Response.ok(simulacao).build();
    }
}
