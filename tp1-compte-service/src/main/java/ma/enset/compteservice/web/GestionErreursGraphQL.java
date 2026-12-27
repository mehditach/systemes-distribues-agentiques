package ma.enset.compteservice.web;

import graphql.GraphQLError;
import graphql.schema.DataFetchingEnvironment;
import ma.enset.compteservice.exceptions.CompteIntrouvableException;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class GestionErreursGraphQL {

    @GraphQlExceptionHandler
    public GraphQLError compteIntrouvable(CompteIntrouvableException e, DataFetchingEnvironment env) {
        return GraphQLError.newError()
                .errorType(ErrorType.NOT_FOUND)
                .message(e.getMessage())
                .path(env.getExecutionStepInfo().getPath())
                .build();
    }
}
