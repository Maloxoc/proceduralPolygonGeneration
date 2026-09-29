package com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.state;

import com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.HalfEdgeMesh;

/**
 * The result of a generation by {@link com.hawhamburg.wcw569.proceduralpolygongeneration.datastructures.halfEdgeMesh.generation.HalfEdgeMeshGenerator}
 */
public record GenerationResult(GenerationState state, HalfEdgeMesh mesh) {
    /**
     * Creates a new instance marked as successful
     * @param mesh the generated mesh
     * @return the new instance
     */
    public static GenerationResult success(HalfEdgeMesh mesh) {
        return new GenerationResult(GenerationState.SUCCESS, mesh);
    }

    /**
     * Creates a new instance marked as failure
     * @param mesh the generated mesh
     * @return the new instance
     */
    public static GenerationResult fail(HalfEdgeMesh mesh) {
        return new GenerationResult(GenerationState.FAILURE, mesh);
    }

    /**
     * Creates a new instance marked as retryable
     * @return the new instance
     */
    public static GenerationResult retry() {
        return new GenerationResult(GenerationState.RETRY, null);
    }

    /**
     * checks if the generation was successful
     * @return true, if the generation was successful
     */
    public boolean isSuccessful(){
        return this.state == GenerationState.SUCCESS;
    }

    /**
     * checks if the generation should be retried
     * @return true, if the generation should be retried
     */
    public boolean shouldRetry(){
        return this.state == GenerationState.RETRY;
    }

    /**
     * Encodes the state of a generation attempt
     */
    private enum GenerationState {
        SUCCESS,
        FAILURE,
        RETRY,
    }
}
