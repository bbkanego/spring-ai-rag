package com.seerworks.ai.rag.dao;

import com.seerworks.ai.rag.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountDao extends JpaRepository<Account, Long> {

}
