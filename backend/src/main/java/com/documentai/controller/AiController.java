package com.documentai.controller;
import com.documentai.model.Document;
import com.documentai.repo.DocumentRepository;
import com.documentai.service.LogService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.util.*;
@RestController @RequestMapping("/api/ai")
public class AiController {
 private final DocumentRepository docs;private final LogService logs;private final String key,model;private final RestClient client=RestClient.create();
 public AiController(DocumentRepository d,LogService l,@Value("${gemini.api-key}")String k,@Value("${gemini.model}")String m){docs=d;logs=l;key=k;model=m;}
 public record Request(Long documentId,String text,String targetLanguage){}
 @PostMapping("/summarize") public Map<String,String> summarize(@RequestBody Request r,java.security.Principal p){return run("SUMMARIZE",r,p,"Create a clear, structured summary with headings and concise bullet points.");}
 @PostMapping("/extract") public Map<String,String> extract(@RequestBody Request r,java.security.Principal p){return run("EXTRACT",r,p,"Extract key information. Identify people, organizations, dates, amounts, decisions, risks and action items. Use clear headings and bullet points.");}
 @PostMapping("/translate") public Map<String,String> translate(@RequestBody Request r,java.security.Principal p){if(r.targetLanguage()==null||r.targetLanguage().isBlank())throw new IllegalArgumentException("targetLanguage is required");return run("TRANSLATE",r,p,"Translate the document accurately into "+r.targetLanguage()+". Preserve names, dates, figures and structure.");}
 private Map<String,String> run(String op,Request r,java.security.Principal p,String instruction){
  String source=r.text();
  if(r.documentId()!=null){Document d=docs.findById(r.documentId()).orElseThrow();if(!d.owner.email.equals(p.getName()))throw new org.springframework.security.access.AccessDeniedException("Not your document");source=d.extractedText;}
  if(source==null||source.isBlank())throw new IllegalArgumentException("Document text is empty");
  if(key==null||key.isBlank())throw new IllegalStateException("Gemini API key is not configured. Set GEMINI_API_KEY in .env.");
  String prompt=instruction+"\n\nDocument:\n"+source.substring(0,Math.min(source.length(),28000));
  try{
   Map<String,Object> body=Map.of("contents",List.of(Map.of("parts",List.of(Map.of("text",prompt)))));
   Map response=client.post().uri("https://generativelanguage.googleapis.com/v1beta/models/"+model+":generateContent?key="+key).contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(Map.class);
   List candidates=(List)response.get("candidates");Map first=(Map)candidates.get(0);Map content=(Map)first.get("content");List parts=(List)content.get("parts");String out=String.valueOf(((Map)parts.get(0)).get("text"));
   logs.usage(p.getName(),op,model,true);return Map.of("result",out,"operation",op);
  }catch(Exception e){logs.usage(p.getName(),op,model,false);throw new IllegalStateException("AI request failed: "+e.getMessage());}
 }
}
