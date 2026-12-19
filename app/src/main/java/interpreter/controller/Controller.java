package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.IHeap;
import interpreter.repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller {
    private final IRepository repo;
    private boolean displayFlag;
    private ExecutorService executor;

    public Controller(IRepository repo, boolean displayFlag) {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public boolean getDisplayFlag() {
        return displayFlag;
    }

    public void setDisplayFlag(boolean displayFlag) {
        this.displayFlag = displayFlag;
    }

    public List<PrgState> removeCompletedPrg(List<PrgState> inPrgList) {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    public void oneStepForAllPrg(List<PrgState> prgList) throws MyException, InterruptedException {
        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
            displayCurrentState(prg);
        }

        List<Callable<Optional<PrgState>>> callList = prgList.stream()
                .map((PrgState p) -> (Callable<Optional<PrgState>>) p::oneStep)
                .toList();

        List<PrgState> newPrgList = new ArrayList<>();
        for (Future<Optional<PrgState>> future : executor.invokeAll(callList)) {
            try {
                future.get().ifPresent(newPrgList::add);
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof MyException me) {
                    throw me;
                }
                throw new MyException("unexpected error: " + cause);
            }
        }

        prgList.addAll(newPrgList);

        for (PrgState prg : prgList) {
            repo.logPrgStateExec(prg);
            displayCurrentState(prg);
        }

        repo.setPrgList(prgList);
    }

    public void allStep() throws MyException, InterruptedException {
        executor = Executors.newFixedThreadPool(2);
        try {
            List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
            while (!prgList.isEmpty()) {
                collectGarbage(prgList);
                oneStepForAllPrg(prgList);
                prgList = removeCompletedPrg(repo.getPrgList());
            }
        } finally {
            executor.shutdownNow();
        }
    }

    public boolean runOneRound() throws MyException, InterruptedException {
        if (executor == null) {
            executor = Executors.newFixedThreadPool(2);
        }
        List<PrgState> prgList = removeCompletedPrg(repo.getPrgList());
        if (prgList.isEmpty()) {
            shutdown();
            return false;
        }
        try {
            collectGarbage(prgList);
            oneStepForAllPrg(prgList);
            return true;
        } catch (MyException | InterruptedException e) {
            shutdown();
            throw e;
        }
    }

    public boolean isFinished() {
        return removeCompletedPrg(repo.getPrgList()).isEmpty();
    }

    public List<PrgState> getPrgList() {
        return repo.getPrgList();
    }

    public void shutdown() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }


    private void collectGarbage(List<PrgState> prgList) {
        Set<Integer> roots = GarbageCollector.getAddrFromSymTable(
                prgList.stream()
                        .flatMap(p -> p.getSymTable().toMap().values().stream())
                        .toList()
        );
        IHeap heap = prgList.getFirst().getHeap();
        heap.setContent(GarbageCollector.safeGarbageCollector(roots, heap.getContent()));
    }

    private void displayCurrentState(PrgState state) {
        if (displayFlag) {
            System.out.println(state.toString());
            System.out.println("----------------------------------------");
        }
    }

    public IRepository getRepo() {
        return repo;
    }
}