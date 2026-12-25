package com.tesfai.familyancestors.repository;

import com.tesfai.familyancestors.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
    @Query("""
            SELECT p
            FROM Person p
            LEFT JOIN p.father f
            WHERE LOWER(p.firstName) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(f.firstName) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY p.firstName
            """)
    List<Person> searchPersons(@Param("query") String query);

    List<Person> findByFather_Id(Long fatherId);

    List<Person> findByMother_Id(Long motherId);


    @Query("""
            SELECT p
            FROM Person p
            WHERE p.father.id = :parentId
                OR p.mother.id = :parentId
            ORDER BY p.firstName
            """)
    List<Person> findChildrenByParentId(@Param("parentId") Long parentId);


    @Query("""
            SELECT DISTINCT p
            FROM Person p
            WHERE p.id <> :personId
              AND (
                  (p.father.id IS NOT NULL AND
                   p.father.id = (
                       SELECT x.father.id FROM Person x
                       WHERE x.id = :personId
                   ))
                  OR
                  (p.mother.id IS NOT NULL AND
                   p.mother.id = (
                       SELECT x.mother.id FROM Person x
                       WHERE x.id = :personId
                   ))
              )
            ORDER BY p.firstName
            """)
    List<Person> findSiblings(@Param("personId") Long personId);

}
