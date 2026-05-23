package caixa.resource;

import caixa.dto.SimulacaoConsultaResponseDTO;
import caixa.dto.SimulacaoCriadaResponseDTO;
import caixa.dto.SimulacaoEntradaDTO;
import caixa.service.SimulacaoService;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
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
        SimulacaoCriadaResponseDTO simulacao = simulacaoService.criaSimulacao(entradaDTO);

        return Response.status(Response.Status.CREATED).entity(simulacao).build();
    }

    @GET
    @Path("simulacao-consulta/{id}")
    public Response consultaSimulacaoPorId(@PathParam("id") Long id) {
        SimulacaoConsultaResponseDTO simulacao = simulacaoService.consultaPorId(id);

        return Response.ok(simulacao).build();
    }
}
