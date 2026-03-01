package com.example.logistics;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.*;

class AdditionalTestingRequirementsTest {

    @Test
    void assumptionsAndAssertionsForTreeCenter() {
        Graph tree = sampleLine(5);
        assumeTrue(GraphValidator.isTree(tree));

        var exact = GraphAlgorithms.findCentersByBfs(tree);
        var treeRes = GraphAlgorithms.findCenterInTree(tree);

        assertAll(
                () -> assertIterableEquals(exact.centers(), treeRes.centers()),
                () -> assertEquals(exact.radius(), treeRes.radius()),
                () -> assertTrue(treeRes.radius() >= 0)
        );

        assertThat(treeRes.centers(), containsInAnyOrder(2));
    }

    @Test
    void assumptionsFailForNonTree() {
        Graph cycle = sampleCycle4();
        assumeFalse(GraphValidator.isTree(cycle));
        var exact = GraphAlgorithms.findCentersByBfs(cycle);
        assertThat(exact.radius(), greaterThanOrEqualTo(0));
        assertFalse(GraphValidator.isTree(cycle));
    }

    @Test
    void mockSpyAndCaptorExamples() {
        List<String> mockedList = mock(List.class);
        when(mockedList.size()).thenReturn(3);
        assertEquals(3, mockedList.size());

        ArrayList<Integer> real = new ArrayList<>();
        ArrayList<Integer> spyList = spy(real);
        spyList.add(42);
        verify(spyList).add(42);
        assertTrue(spyList.contains(42));

        Consumer<Integer> consumer = mock(Consumer.class);
        consumer.accept(7);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        verify(consumer).accept(captor.capture());
        assertEquals(7, captor.getValue());
    }

    @Test
    void assertTimeoutForExactAlgorithm() {
        Graph g = sampleLine(50);
        assertTimeout(Duration.ofSeconds(1),
                () -> GraphAlgorithms.findCentersByBfs(g));
    }

    private Graph sampleLine(int n) {
        Graph g = new Graph(n);
        for (int i = 0; i < n - 1; i++) {
            g.addEdge(i, i + 1);
        }
        GraphValidator.validateGraph(g);
        return g;
    }

    private Graph sampleCycle4() {
        Graph g = new Graph(4);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        g.addEdge(2, 3);
        g.addEdge(3, 0);
        return g;
    }
}
