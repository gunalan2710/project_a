package com.typebot.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.typebot.model.Block;
import com.typebot.model.Chatbot;

@Repository
public interface BlockRepository extends JpaRepository<Block, Long> {
    List<Block> findByChatbot(Chatbot chatbot);
    
//    List<Block> findByChatbotOrderByBlockOrder(Chatbot chatbot);
//    Block findByid(long nextBlockId);
    
    List<Block> findByChatbotIdOrderByBlockOrder(Long chatbotId);

	Optional<Block> findFirstByChatbotIdOrderByBlockOrderAsc(Long chatbotId);

	Optional<Block> findTopByChatbotIdOrderByIdDesc(Long chatbotId);
}