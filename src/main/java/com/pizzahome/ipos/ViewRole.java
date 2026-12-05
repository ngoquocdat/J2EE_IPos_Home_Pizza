package com.pizzahome.ipos;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
@ControllerAdvice
class ViewRole {
 @ModelAttribute("uiRole")
 String role(){
  Authentication a=SecurityContextHolder.getContext().getAuthentication();
  if(a==null)return "";
  return a.getAuthorities().stream().map(x->x.getAuthority()).filter(x->x.startsWith("ROLE_")).map(x->x.substring(5)).findFirst().orElse("");
 }
}
