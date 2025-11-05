//package com.typebot.repository;
//
//
//import com.typebot.model.Chatbot;
//import com.typebot.model.LogicBlock;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.util.Optional;
//
//
//@Repository
//public interface LogicBlockRepository extends JpaRepository<LogicBlock, Long> {
//    List<LogicBlock> findByChatbotIdOrderByBlockOrder(Long chatbotId);
//    List<LogicBlock> findByChatbotId(Long chatbotId);
//    
//	Optional<LogicBlock> findByTrueBlockId(Long nextBlockId);
//	
//    
////    LogicBlock findByBlockId(Long nextBlockId);
//}