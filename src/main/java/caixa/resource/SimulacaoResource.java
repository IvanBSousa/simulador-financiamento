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
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/simulacoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@OpenAPIDefinition(tags = {@Tag(name = "Simulacoes", description = "Operacoes de simulacao de financiamentos")},
info = @Info(title = "simulcao", version = "1.0"))


public class SimulacaoResource {

    private final SimulacaoService simulacaoService;

    public SimulacaoResource(SimulacaoService simulacaoService) {
        this.simulacaoService = simulacaoService;
    }

    @POST
    @Operation(summary = "Cria uma simulacao de financiamento")
    public Response simulaFinanciamento(@Valid SimulacaoEntradaDTO entradaDTO) {
        SimulacaoCriadaResponseDTO simulacao = simulacaoService.criaSimulacao(entradaDTO);

        return Response.status(Response.Status.CREATED).entity(simulacao).build();
    }

    @GET
    @Path("/{id}")
    public Response consultaSimulacaoPorId(@PathParam("id") Long id) {
        SimulacaoConsultaResponseDTO simulacao = simulacaoService.consultaPorId(id);

        return Response.ok(simulacao).build();
    }
}
