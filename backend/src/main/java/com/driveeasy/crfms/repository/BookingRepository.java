package com.driveeasy.crfms.repository;
import com.driveeasy.crfms.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    @Query("select count(b) from Booking b where b.vehicle.id = :vid and b.status in :statuses and b.startDate < :end and (b.endDate > :start or b.status = :active)")
    long countOverlap(@Param("vid") Long vid, @Param("statuses") Collection<Booking.Status> statuses,
                      @Param("start") LocalDateTime start, @Param("end") LocalDateTime end, @Param("active") Booking.Status active);

    /** Date-overlap guard: confirmed or active bookings (an active one blocks until it is returned). */
    default long countOverlapping(Long vid, LocalDateTime start, LocalDateTime end) {
        return countOverlap(vid, List.of(Booking.Status.CONFIRMED, Booking.Status.ACTIVE), start, end, Booking.Status.ACTIVE);
    }

    @Query("select count(b) from Booking b where b.driver.id = :did and b.status in :statuses and b.startDate < :end and b.endDate > :start")
    long countDriverOverlap(@Param("did") Long did, @Param("statuses") Collection<Booking.Status> statuses,
                            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findByStatusOrderByStartDateAsc(Booking.Status status);
    List<Booking> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<Booking> findByDriverIdOrderByStartDateDesc(Long driverId);
    List<Booking> findByStatusAndEndDateBefore(Booking.Status status, LocalDateTime t);
    List<Booking> findByStatusAndStartDateBetween(Booking.Status status, LocalDateTime from, LocalDateTime to);
    List<Booking> findByStatusAndEndDateBetween(Booking.Status status, LocalDateTime from, LocalDateTime to);
    long countByStatus(Booking.Status status);
    long countByCustomerIdAndStatus(Long customerId, Booking.Status status);
    long countByDriverIdAndStatus(Long driverId, Booking.Status status);
    boolean existsByVehicleIdAndStatus(Long vehicleId, Booking.Status status);
    boolean existsByVehicleIdAndStatusAndEndDateAfter(Long vehicleId, Booking.Status status, LocalDateTime t);

    @Query("select br.name, coalesce(sum(b.totalBilled), 0), count(b) from Booking b join b.pickupBranch br where b.status = :status group by br.id, br.name order by br.name")
    List<Object[]> revenuePerBranch(@Param("status") Booking.Status status);

    @Query("select v.make, v.model, v.plateNumber, count(b) from Booking b join b.vehicle v where b.status <> :cancelled group by v.id, v.make, v.model, v.plateNumber order by count(b) desc")
    List<Object[]> mostRented(@Param("cancelled") Booking.Status cancelled);

    @Query("select coalesce(sum(b.totalBilled), 0) from Booking b where b.customer.id = :cid and b.status = :status")
    java.math.BigDecimal totalBilledForCustomer(@Param("cid") Long cid, @Param("status") Booking.Status status);
}
