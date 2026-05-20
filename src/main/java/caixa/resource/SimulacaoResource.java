package caixa.resource;

import caixa.dto.EntradaDTO;
import caixa.service.SimulacaoService;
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
    public Response simulaFinanciamento(EntradaDTO entradaDTO) {

        simulacaoService.criaSimulacao(entradaDTO);
        return Response.status(Response.Status.CREATED).build();
    }
}
