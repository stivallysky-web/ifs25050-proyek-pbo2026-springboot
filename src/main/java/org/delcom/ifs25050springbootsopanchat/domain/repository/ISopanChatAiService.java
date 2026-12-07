package org.delcom.ifs25050springbootsopanchat.domain.repository;

import org.delcom.ifs25050springbootsopanchat.domain.entity.GeneratedDraft;
import java.util.List;

public interface ISopanChatAiService {
    List<GeneratedDraft> generateDrafts(String userPrompt, String contextInfo, List<String> recipients);
}
