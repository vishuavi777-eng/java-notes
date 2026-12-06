package com.vishwambhar.microservices.employee_service.cache;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Service
class EmployeeDepartments {
    static final String CACHE = "employee-departments";
    private final DepartmentRepository source;

    EmployeeDepartments(DepartmentRepository source) { this.source = source; }

    @Cacheable(cacheNames = CACHE, key = "#p0")
    public String read(long id) {
        return source.read(id);
    }

    // Controller has no enclosing transaction. The separate transactional writer
    // commits before this method returns successfully and its eviction runs.
    @CacheEvict(cacheNames = CACHE, key = "#p0")
    public String update(long id, String department, boolean simulateRollback) {
        return source.update(id, department, simulateRollback);
    }
}
