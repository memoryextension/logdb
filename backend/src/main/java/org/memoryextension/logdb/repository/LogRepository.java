package org.memoryextension.logdb.repository;

import org.memoryextension.logdb.entity.Log;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LogRepository extends JpaRepository<Log, Long> {
    List<Log> findByApp(String app);
    List<Log> findByUser(String user);
    List<Log> findByAppAndUser(String app, String user);
}
