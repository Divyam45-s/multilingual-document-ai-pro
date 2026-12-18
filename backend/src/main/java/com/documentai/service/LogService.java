package com.documentai.service;
import com.documentai.model.*;
import com.documentai.repo.*;
import org.springframework.stereotype.Service;
@Service
public class LogService {
 private final ActivityLogRepository activity; private final AiUsageLogRepository usage;
 public LogService(ActivityLogRepository a,AiUsageLogRepository u){activity=a;usage=u;}
 public void activity(String email,String action,String detail){activity.save(new ActivityLog(email,action,detail));}
 public void usage(String email,String op,String model,boolean ok){usage.save(new AiUsageLog(email,op,model,ok));}
}
