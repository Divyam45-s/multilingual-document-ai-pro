package com.documentai.controller;
import com.documentai.model.*;
import com.documentai.repo.*;
import com.documentai.service.LogService;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.file.*;
import java.util.*;
@RestController @RequestMapping("/api/documents")
public class DocumentController {
 private final DocumentRepository docs;private final UserRepository users;private final LogService logs;private final Path dir;
 public DocumentController(DocumentRepository d,UserRepository u,LogService l,@Value("${app.upload-dir}")String path)throws IOException{docs=d;users=u;logs=l;dir=Paths.get(path);Files.createDirectories(dir);}
 @PostMapping("/upload") public ResponseEntity<?> upload(@RequestParam("file")MultipartFile file,java.security.Principal p)throws Exception{
  if(file.isEmpty())return ResponseEntity.badRequest().body(Map.of("message","Choose a file"));
  String name=Objects.requireNonNullElse(file.getOriginalFilename(),"document").replaceAll("[^a-zA-Z0-9._-]","_");
  String ext=name.toLowerCase();if(!(ext.endsWith(".pdf")||ext.endsWith(".docx")||ext.endsWith(".txt")))return ResponseEntity.badRequest().body(Map.of("message","Only PDF, DOCX and TXT files are supported"));
  if(file.getSize()>20L*1024*1024)return ResponseEntity.badRequest().body(Map.of("message","Maximum file size is 20 MB"));
  String stored=UUID.randomUUID()+"_"+name;Path target=dir.resolve(stored).normalize();if(!target.startsWith(dir))throw new IllegalArgumentException("Invalid filename");
  file.transferTo(target);
  String content;
  if(ext.endsWith(".pdf")){try(var pdf=Loader.loadPDF(target.toFile())){content=new PDFTextStripper().getText(pdf);}}
  else if(ext.endsWith(".docx")){try(var in=Files.newInputStream(target);var doc=new XWPFDocument(in)){StringBuilder b=new StringBuilder();doc.getParagraphs().forEach(x->b.append(x.getText()).append('\n'));content=b.toString();}}
  else content=Files.readString(target);
  User owner=users.findByEmail(p.getName()).orElseThrow();Document d=new Document();d.owner=owner;d.originalName=name;d.storedName=stored;d.contentType=file.getContentType();d.sizeBytes=file.getSize();d.extractedText=content;d.status="READY";docs.save(d);logs.activity(p.getName(),"UPLOAD",name);
  return ResponseEntity.ok(Map.of("id",d.id,"name",d.originalName,"size",d.sizeBytes,"status",d.status,"createdAt",d.createdAt));
 }
 @GetMapping public List<Map<String,Object>> mine(java.security.Principal p){return docs.findByOwnerEmailOrderByCreatedAtDesc(p.getName()).stream().map(d->Map.<String,Object>of("id",d.id,"name",d.originalName,"size",d.sizeBytes,"status",d.status,"createdAt",d.createdAt)).toList();}
 @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable Long id,java.security.Principal p){Document d=docs.findById(id).orElse(null);if(d==null||!d.owner.email.equals(p.getName()))return ResponseEntity.notFound().build();try{Files.deleteIfExists(dir.resolve(d.storedName));}catch(IOException ignored){}docs.delete(d);logs.activity(p.getName(),"DELETE",d.originalName);return ResponseEntity.noContent().build();}
 @GetMapping("/{id}/text") public ResponseEntity<?> text(@PathVariable Long id,java.security.Principal p){Document d=docs.findById(id).orElse(null);if(d==null||!d.owner.email.equals(p.getName()))return ResponseEntity.notFound().build();return ResponseEntity.ok(Map.of("text",d.extractedText));}
}
