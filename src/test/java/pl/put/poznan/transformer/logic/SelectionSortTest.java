package pl.put.poznan.transformer.logic;

class SelectionSortTest extends SortAlgorithmContractTest {
    @Override
    protected <T> SortAlgorithm<T> algorithm() {
        return new SelectionSort<>();
    }
}
