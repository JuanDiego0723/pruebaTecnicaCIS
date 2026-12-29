package co.com.proteccion.cis.retiros.domain.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/** Festivos conocidos. Un año se considera cargado si tiene al menos un festivo. */
public final class CalendarioFestivos {

    private final Set<LocalDate> festivos;
    private final Set<Integer> aniosCargados;

    public CalendarioFestivos(Collection<LocalDate> festivos) {
        this.festivos = Set.copyOf(festivos);
        this.aniosCargados = this.festivos.stream().map(LocalDate::getYear).collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Primer día hábil estrictamente posterior a la fecha.
     *
     * @throws CalendarioNoDisponibleException si el cálculo llega a un año sin festivos cargados
     */
    public LocalDate siguienteDiaHabil(LocalDate fecha) {
        LocalDate candidata = fecha.plusDays(1);
        while (!esHabil(candidata)) {
            candidata = candidata.plusDays(1);
        }
        return candidata;
    }

    private boolean esHabil(LocalDate fecha) {
        DayOfWeek dia = fecha.getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            return false;
        }
        if (!aniosCargados.contains(fecha.getYear())) {
            throw new CalendarioNoDisponibleException(fecha.getYear());
        }
        return !festivos.contains(fecha);
    }
}
