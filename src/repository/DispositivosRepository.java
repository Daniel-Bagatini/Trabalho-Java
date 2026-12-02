package repository;

import DAO.DispositivosDAO;
import Vigilancia.Dispositivos;
import java.util.List;

public class DispositivosRepository implements Repository<Dispositivos, Integer> {

    private final DispositivosDAO dispositivosDAO;

    public DispositivosRepository() {
        this(new DispositivosDAO());
    }

    DispositivosRepository(DispositivosDAO dispositivosDAO) {
        this.dispositivosDAO = dispositivosDAO;
    }

    @Override
    public void salvar(Dispositivos dispositivo) {
        dispositivosDAO.salvar(dispositivo);
    }

    @Override
    public List<Dispositivos> buscarTodos() {
        return dispositivosDAO.buscarTodos();
    }

    public Dispositivos buscarPorIdDispositivo(int idDispositivo) {
        return dispositivosDAO.buscarPorIdDispositivo(idDispositivo);
    }

    @Override
    public Dispositivos buscarPorId(Integer identificador) {
        return dispositivosDAO.buscarPorId(identificador);
    }

    public boolean atualizar(Dispositivos dispositivo) {
        return dispositivosDAO.atualizar(dispositivo);
    }

    public boolean deletarPorId(int idDispositivo) {
        return dispositivosDAO.deletarPorId(idDispositivo);
    }
}
