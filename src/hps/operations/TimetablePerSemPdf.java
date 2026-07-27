/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package hps.operations;

/**
 *
 * @author Helmut
 */

import com.lowagie.text.BadElementException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfCell;
import hps.controller.AMSUtility;
import hps.controller.ConnectionDB;
import hps.controller.DBObject;
import hps.controller.ReportUtil;
import hps.controller.SQLHelper;
import java.awt.Desktop;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;


public class TimetablePerSemPdf implements java.lang.Runnable{
  
     java.awt.Desktop deskTop = Desktop.getDesktop();
    
    DBObject dbObject;
    
    int numberSeq = 0;
    
    public static java.sql.Connection connectDB = null;
    
//    public java.lang.String dbUserName = null;
//    
//    org.netbeans.lib.sql.pool.PooledConnectionSource pConnDB = null;
    
    boolean threadCheck = true;
    
    java.lang.Thread threadSample;
    
    com.lowagie.text.Font pFontHeader = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10, Font.BOLD);
    com.lowagie.text.Font pFontHeader1 = FontFactory.getFont(FontFactory.TIMES_ROMAN, 10, Font.NORMAL);
    
   
    java.lang.Runtime rtThreadSample = java.lang.Runtime.getRuntime();
    
    java.lang.Process prThread;
    AMSUtility label = new AMSUtility();
    private String courseID, sessionID;
    public void TimetablePerSemPdf(String session) {
        connectDB = ConnectionDB.getInstance().getCon();
        sessionID=session;
        dbObject = new DBObject();
        
        threadSample = new java.lang.Thread(this, "SampleThread");
        
        System.out.println("threadSample created");
        
        threadSample.start();
        
        System.out.println("threadSample fired");
        
    }
    
    
     @Override
    public void run() {
        
        System.out.println("System has entered running mode");
        
        while (threadCheck) {
            
            System.out.println("O.K. see how we execute target program");
            
            this.generatePdf();
            
            try {
                
                System.out.println("Right, let's wait for task to complete of fail");
                
                java.lang.Thread.currentThread().sleep(200);
                
                System.out.println("It's time for us threads to get back to work after the nap");
                
            } catch(java.lang.InterruptedException IntExec) {
                
                System.out.println(IntExec.getMessage());
                
            }
            
            threadCheck = false;
            
            
            System.out.println("We shall be lucky to get back to start in one piece");
            
        }
    }
    
    public void generatePdf() {
       
        try {
            
            java.io.File tempFile = java.io.File.createTempFile("REP"+label.getDateLable()+"_", ".pdf");
            
            tempFile.deleteOnExit();
            
            java.lang.Runtime rt = java.lang.Runtime.getRuntime();
            
            java.lang.String debitTotal = null;
            
            java.lang.String creditTotal = null;
            com.lowagie.text.Document docPdf = new com.lowagie.text.Document(PageSize.A4.rotate());
            
            try {
                
                try {
                    
                    com.lowagie.text.pdf.PdfWriter.getInstance(docPdf, new java.io.FileOutputStream(tempFile));
                    
                    
                    String date = null;
                    try {
                        java.sql.Statement st4 = connectDB.createStatement();
                        
                        java.sql.ResultSet rset4 = st4.executeQuery("SELECT date(now()) as Date");
                        while(rset4.next())
                            date = rset4.getObject(1).toString();
                        
//                        com.lowagie.text.HeaderFooter headerFoter = new com.lowagie.text.HeaderFooter(new Phrase(""+compName+""),false);// FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 14, Font.BOLDITALIC,java.awt.Color.blue)));
//                        headerFoter.setAlignment(com.lowagie.text.HeaderFooter.ALIGN_CENTER);
//                        headerFoter.setRight(5);
//                        docPdf.setHeader(headerFoter);
                        
                    } catch(java.sql.SQLException SqlExec) {
                        
                        javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), SqlExec.getMessage());
                        
                    }
                    
                    com.lowagie.text.HeaderFooter footer = new com.lowagie.text.HeaderFooter(new Phrase("Timetable Per Semester- Page: "), true);// FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 12, Font.BOLDITALIC,java.awt.Color.blue));
                    
                    docPdf.setFooter(footer);
                    
                    
                    docPdf.open();
                    
                    ReportUtil.addCenteredTitlePage(docPdf, connectDB);
                    try {
                        
                        
                        com.lowagie.text.pdf.PdfPTable table = new com.lowagie.text.pdf.PdfPTable(6);
                        
                        int headerwidths[] = {10, 18, 18, 18, 18, 18};
                        
                        table.setWidths(headerwidths);
                        
                        table.setWidthPercentage((100));
                        table.getDefaultCell().setBorder(Rectangle.BOTTOM);
                        
                        
                        
                        Phrase phrase; 
                        table.getDefaultCell().setColspan(6);
                        
                        phrase=new Phrase(" ");
                        table.addCell(phrase);
                        
                        table.getDefaultCell().setBorder(PdfCell.TOP | PdfCell.BOTTOM | PdfCell.LEFT | PdfCell.RIGHT);
                        
                        java.text.DateFormat dateFormat = java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM);
                        
                        table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_CENTER);
                        phrase=new Phrase("Timetable Per Semester", pFontHeader);
                        table.addCell(phrase);
                        
                        //retrieve the session name and period
                        
                        ResultSet rss2=SQLHelper.getResultset(connectDB, "select session_name||' '||period from academic_sessions where session_id='"+sessionID+"'  ");
                        while(rss2.next()){
                            phrase=new Phrase("Academic Session:   "+dbObject.getDBObject(rss2.getObject(1), "-"), pFontHeader);
                            table.addCell(phrase);
                        }
                        
                        table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_RIGHT);
                        phrase = new Phrase("Printed On  :" +date , pFontHeader);
                        table.addCell(phrase);
                        
                        table.getDefaultCell().setColspan(3);
                        
                        table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_LEFT);
                        
                        //retrieve the course name
                        ResultSet rss1=SQLHelper.getResultset(connectDB, "select distinct(t.course_id), course_name from timetable_management t, "
                                + "courses_register c where c.course_id=t.course_id and session_id='"+sessionID+"' ");
                        while(rss1.next()){
                            courseID=rss1.getString(1);
                            
                            table.getDefaultCell().setColspan(6);
                            
                            phrase=new Phrase(" ");
                            table.addCell(phrase);
                            
                            table.getDefaultCell().setColspan(3);
                            
                            phrase=new Phrase("Course ID:   "+dbObject.getDBObject(rss1.getObject(1), "-"), pFontHeader);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("Course Name:   "+dbObject.getDBObject(rss1.getObject(2), "-"), pFontHeader);
                            table.addCell(phrase);
                            
                            table.getDefaultCell().setColspan(1);
                        
                            table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_CENTER); 

                            phrase = new Phrase(" ",pFontHeader);
                            table.addCell(phrase);

                            //Select the time table time range from morning to evening
                            ResultSet rss3=SQLHelper.getResultset(connectDB, "select time_in||' - '||time_in::time + interval '1.5 hours' from timetable_timein "
                                    + "order by sequencing");
                            while(rss3.next()){
                                phrase=new Phrase(dbObject.getDBObject(rss3.getObject(1), "-"), pFontHeader);
                                table.addCell(phrase);
                            }

                            table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_LEFT);

                            //select the day of week
                            for(int i=1;i<=5;i++){
                                ResultSet rss4=SQLHelper.getResultset(connectDB, "select day from weekdays where no="+i+" order by no");
                                while(rss4.next()){
                                    phrase=new Phrase(dbObject.getDBObject(rss4.getObject(1), "-"), pFontHeader1);
                                    table.addCell(phrase);
                                }
                                //select the units that will be taught for the time slot number j and day no i
                                for(int j=1;j<=5;j++){
                                    ResultSet rss5=SQLHelper.getResultset(connectDB, "select unit_name,room, upper(first_name||' '||middle_name||' '||last_name) as names "
                                            + " from timetable_management t, units_register u, staff_registration s  "
                                            + "where u.unit_code=t.unit_code and day_of_week=(select day from weekdays where no="+i+") and s.staff_id=t.staff_id "
                                            + "and time_in=(select time_in from timetable_timein where sequencing="+j+") and t.course_id='"+courseID+"' and session_id='"+sessionID+"' ");
                                    String unitName=null, room=null, names=null;
                                    while(rss5.next()){
                                        unitName=rss5.getString(1);
                                        room=rss5.getString(2);
                                        names=rss5.getString(3);
                                    }
                                    if(unitName!=null){
                                        phrase=new Phrase(unitName+"\n ("+room+") \n ("+names+")", pFontHeader1);
                                        table.addCell(phrase);
                                    }
                                    else{
                                        phrase=new Phrase("-", pFontHeader1);
                                        table.addCell(phrase);
                                    }

                                }

                            }
                        }
                        
                        docPdf.add(table);
                        
                      
                    } catch(com.lowagie.text.BadElementException BadElExec) {
                        
                        javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), BadElExec.getMessage());
                        
                    }
                    
                } catch(java.io.FileNotFoundException fnfExec) {
                    
                    javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), fnfExec.getMessage());
                    
                } catch (BadElementException | SQLException ex) {
                    Logger.getLogger(TimetablePerSemPdf.class.getName()).log(Level.SEVERE, null, ex);
                }
            } catch(com.lowagie.text.DocumentException lwDocexec) {
                
                javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), lwDocexec.getMessage());
                
            }
            
            docPdf.close();
            
            deskTop.open(tempFile);
            
            
            
        } catch(java.io.IOException IOexec) {
            
            javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), IOexec.getMessage());
            
        }
        
        
        
    }
    
    
    public java.lang.Object[] getListofStaffNos() {
        
        java.lang.Object[] listofStaffNos = null;
        
        java.util.Vector listStaffNoVector = new java.util.Vector(1,1);
        
        
        
        listofStaffNos = listStaffNoVector.toArray();
        System.out.println("Done list of Staff Nos ...");
        return listofStaffNos;
    }
     
    
    
    
}







