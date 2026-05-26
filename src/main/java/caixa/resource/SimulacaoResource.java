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
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/simulacoes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)

public class SimulacaoResource {

    private final SimulacaoService simulacaoService;

    public SimulacaoResource(SimulacaoService simulacaoService) {
        this.simulacaoService = simulacaoService;
    }

    @POST
    @Operation(summary = "Simula financiamento",
            description = "Recebe os dados de entrada para a simulacao, realiza os calculos e retorna os resultados.")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Simulacao criada com sucesso"),
            @APIResponse(responseCode = "400", description = "Dados de entrada invalidos")
    })
    public Response simulaFinanciamento(@Valid SimulacaoEntradaDTO entradaDTO) {
        SimulacaoCriadaResponseDTO simulacao = simulacaoService.criaSimulacao(entradaDTO);

        return Response.status(Response.Status.CREATED).entity(simulacao).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consulta simulação por ID",
            description = "Consulta uma simulação pelo seu ID.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Simulação encontrada com sucesso"),
            @APIResponse(responseCode = "404", description = "Simulação não encontrada")
    })
    public Response consultaSimulacaoPorId(@PathParam("id") Long id) {
        SimulacaoConsultaResponseDTO simulacao = simulacaoService.consultaPorId(id);

        return Response.ok(simulacao).build();
    }
}
