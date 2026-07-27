/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package hps.reports;

import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfCell;
import hps.controller.AMSUtility;
import hps.controller.ConnectionDB;
import hps.controller.DBObject;
import hps.controller.Format2Currency;
import hps.controller.ReportUtil;
import hps.controller.SQLHelper;
import java.awt.Desktop;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author Helmut
 */

public class ClientStatementWithDatesPdf implements java.lang.Runnable{
/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */


     java.awt.Desktop deskTop = Desktop.getDesktop();
    
    DBObject dbObject;
    
    int numberSeq = 0;
    
    public static java.sql.Connection connectDB = null;
    
    public java.lang.String dbUserName = null;
    
    org.netbeans.lib.sql.pool.PooledConnectionSource pConnDB = null;
    
    boolean threadCheck = true;
    
    java.lang.Thread threadSample;
    
    com.lowagie.text.Font pFontHeader = FontFactory.getFont(FontFactory.TIMES_ROMAN, 7, Font.BOLD);
    com.lowagie.text.Font pFontHeader2 = FontFactory.getFont(FontFactory.TIMES_ROMAN, 8, Font.BOLD);
    com.lowagie.text.Font pFontHeader1 = FontFactory.getFont(FontFactory.TIMES_ROMAN, 7, Font.NORMAL);
    
   
    java.lang.Runtime rtThreadSample = java.lang.Runtime.getRuntime();
    
    java.lang.Process prThread;
    AMSUtility label = new AMSUtility();
    Date beginDate, endDate;
    String clientID, paymentID;
    Format2Currency format;
    public void ClientStatementWithDatesPdf(String client, String payment, Date begin, Date end) {
        
        connectDB =ConnectionDB.getInstance().getCon();
        beginDate=begin;
        endDate=end;
            clientID=client;
            paymentID=payment;
        dbObject = new DBObject();
        
        format=new Format2Currency();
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
                
                Thread.sleep(200);
                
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
            
            java.io.File tempFile = java.io.File.createTempFile("REP"+AMSUtility.getDateLable()+"_", ".pdf");
            
            tempFile.deleteOnExit();
            
            java.lang.Runtime rt = java.lang.Runtime.getRuntime();
            
            java.lang.String debitTotal = null;
            
            java.lang.String creditTotal = null;
            com.lowagie.text.Document docPdf = new com.lowagie.text.Document(PageSize.A4);
            
                
                    
                    com.lowagie.text.pdf.PdfWriter.getInstance(docPdf, new java.io.FileOutputStream(tempFile));
//                    ReportUtil.addCenteredTitlePage(docPdf, connectDB);
                    
                    String date = null;
                      java.sql.Statement st3 = connectDB.createStatement();
                        java.sql.Statement st4 = connectDB.createStatement();
                        
                        java.sql.ResultSet rset4 = st4.executeQuery("SELECT date(now()) as Date");
                        
                        while(rset4.next())
                            date = rset4.getObject(1).toString();
                        
                    
                    
                    com.lowagie.text.HeaderFooter footer = new com.lowagie.text.HeaderFooter(new Phrase("Client Statement- Page: "), true);// FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 12, Font.BOLDITALIC,java.awt.Color.blue));
                    
                    docPdf.setFooter(footer);
                    
                    
                    docPdf.open();
                    
                    ReportUtil.addCenteredTitlePage(docPdf, connectDB);
                        
                        
                        com.lowagie.text.pdf.PdfPTable table = new com.lowagie.text.pdf.PdfPTable(2);
                        
                        int headerwidths[] = {50, 50};
                        
                        table.setWidths(headerwidths);
                        
                        table.setWidthPercentage((100));
                        table.getDefaultCell().setBorder(Rectangle.BOTTOM);
                        
                        table.getDefaultCell().setColspan(2);
                        
                        
                        Phrase phrase; 
                        
                        phrase=new Phrase(" ");
                        table.addCell(phrase);
                        
//                        table.getDefaultCell().setBorder(PdfCell.TOP | PdfCell.BOTTOM | PdfCell.LEFT | PdfCell.RIGHT);
                        table.getDefaultCell().setBorder(PdfCell.LEFT | PdfCell.RIGHT);
                        
                        java.text.DateFormat dateFormat = java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM);
                        table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_CENTER);
                        
                        phrase=new Phrase("CLIENT STATEMENT", pFontHeader2);
                        table.addCell(phrase);
                        
                        phrase=new Phrase("Period Selected: From "+dateFormat.format(beginDate)+" To "+dateFormat.format(endDate), pFontHeader2);
                        table.addCell(phrase);
                        
                        table.getDefaultCell().setColspan(2);
                        
                        table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_RIGHT);
                        phrase = new Phrase("Printed On  :" +date , pFontHeader);
                        table.addCell(phrase);
                        
                        phrase=new Phrase(" ");
                        table.addCell(phrase);
                        
                        double total=0.00, amountPaid=0.00, balance=0.00;
                        
                        table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_LEFT);
                        table.getDefaultCell().setColspan(1);
                        
//                        table.getDefaultCell().setBorder(PdfCell.TOP);
//                        table.getDefaultCell().setBorder(PdfCell.LEFT | PdfCell.RIGHT);
                        
                        double principal=0.00, accruedInterest=0.00, recoverableAmount=0.00;
                        
                        ResultSet cus=SQLHelper.getResultset(connectDB, "select distinct(d.client_id), names, phone_no, id_no, apartment_name, house_no from debtors_ledger d, clients_register c \n" +
                            "where d.client_id=c.client_id and  d.client_id='"+clientID+"'");
                        while(cus.next()){
                            
                            phrase=new Phrase("CLIENT ID: "+dbObject.getDBObject(cus.getObject(1), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("CLIENT NAME:  "+dbObject.getDBObject(cus.getObject(2), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("PHONE NO:  "+dbObject.getDBObject(cus.getObject(3), "-"), pFontHeader2);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("ID NO:  "+dbObject.getDBObject(cus.getObject(4), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("APARTMENT  "+dbObject.getDBObject(cus.getObject(5), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("HOUSE NO:  "+dbObject.getDBObject(cus.getObject(6).toString(), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                        }
                        
                        docPdf.add(table);
                        
                        
                        //contains the transactions' data
                        
                        com.lowagie.text.pdf.PdfPTable table1 = new com.lowagie.text.pdf.PdfPTable(8);
                        
                        int headerwidths1[] = {5, 10, 25, 8, 10, 14, 14, 14};
                        
                        table1.setWidths(headerwidths1);
                        
                        table1.setWidthPercentage((100));
                        table1.getDefaultCell().setBorder(Rectangle.BOTTOM);
                        
                        /*
                             DEALING WITH DEPOSITS
                             */
                             
                             table1.getDefaultCell().setColspan(8);
                             
                             table1.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_CENTER);
                             
                             table1.getDefaultCell().setBorder(PdfCell.TOP | PdfCell.BOTTOM | PdfCell.LEFT | PdfCell.RIGHT);
                             
                             phrase=new Phrase("DEPOSITS", pFontHeader2);
                             table1.addCell(phrase);
                             
                             table1.getDefaultCell().setColspan(1);
                             
                             table1.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_LEFT);
                             
                             int count=1;
                             
                             double newEnding=0.00;
                             
                             table1.getDefaultCell().setBorder(PdfCell.LEFT | PdfCell.RIGHT);
                             
                             ResultSet rr1=SQLHelper.getResultset(connectDB, "select DISTINCT(identifier), debit as receivable, credit as paid, description, payment_id, \n" +
                            "date::Date, category from debtors_ledger where client_id='"+clientID+"' and "
                                    + "category  in (select name from coa_specifics where refundable=true) AND SEPARATOR='FOR DEPOSITS' "
                                    + "-- and date::date between '"+beginDate+"' and '"+endDate+"' ORDER BY date asc, debit desc");
                             
                             while(rr1.next()){
                                 double receivable=rr1.getDouble(2);
                                 double paid=rr1.getDouble(3);
                                 
                                 phrase=new Phrase(""+count+"", pFontHeader1);
                                 table1.addCell(phrase);
                                 
                                 phrase=new Phrase(dbObject.getDBObject(rr1.getString(1), "-"), pFontHeader1);
                                 table1.addCell(phrase);
                                 
                                 phrase=new Phrase(dbObject.getDBObject(rr1.getString(4), "-"), pFontHeader1);
                                 table1.addCell(phrase);
                                 
                                 phrase=new Phrase(dbObject.getDBObject(rr1.getString(5), "-"), pFontHeader1);
                                 table1.addCell(phrase);
                                 
                                 phrase=new Phrase(dbObject.getDBObject(rr1.getObject(6), "-"), pFontHeader1);
                                 table1.addCell(phrase);
                                 
                                 phrase=new Phrase(dbObject.getDBObject(format.Format2Currency(String.valueOf(receivable)), "-"), pFontHeader1);
                                 table1.addCell(phrase);
                                 
                                 phrase=new Phrase(dbObject.getDBObject(format.Format2Currency(String.valueOf(paid)), "-"), pFontHeader1);
                                 table1.addCell(phrase);
                                 
                                 newEnding+=(receivable);
                                 
                                 phrase=new Phrase(dbObject.getDBObject(format.Format2Currency(String.valueOf(newEnding)), " "), pFontHeader1);
                                 table1.addCell(phrase);
                                 
                                 count++;
                             }
                             
                             table1.getDefaultCell().setColspan(8);
                             table1.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_CENTER);
                             
                            table1.getDefaultCell().setBorder(PdfCell.TOP | PdfCell.LEFT | PdfCell.RIGHT | PdfCell.BOTTOM);
//                             
                             phrase=new Phrase("PAYMENTS", pFontHeader2);
                             table1.addCell(phrase);
                             
//                             phrase=new Phrase(" ");
//                             table1.addCell(phrase);
                        
                        table1.getDefaultCell().setColspan(1);
                        
                        table1.getDefaultCell().setBorder(PdfCell.TOP | PdfCell.BOTTOM | PdfCell.LEFT | PdfCell.RIGHT);
                        
                        table1.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_LEFT);
                        
                        phrase = new Phrase("#",pFontHeader);
                        table1.addCell(phrase);
                        
                        phrase = new Phrase("ID",pFontHeader);
                        table1.addCell(phrase);
                        
                        phrase = new Phrase("Description",pFontHeader);
                        table1.addCell(phrase);
                        
                        phrase = new Phrase("Payment ID",pFontHeader);
                        table1.addCell(phrase);    
                        
                        phrase = new Phrase("Date",pFontHeader);
                        table1.addCell(phrase);
                        
                        phrase = new Phrase("Amount Receivable",pFontHeader);
                        table1.addCell(phrase);
                        
                        phrase = new Phrase("Amount Paid",pFontHeader);
                        table1.addCell(phrase);
                        
                        phrase = new Phrase("Running Tot",pFontHeader);
                        table1.addCell(phrase);
                        
                            java.sql.Statement st = connectDB.createStatement();
                            
                            java.sql.ResultSet rset;
                            
                            double endingBal=0.00;
                            
                            String category=null;
                            
                            table1.getDefaultCell().setBorder(PdfCell.LEFT | PdfCell.RIGHT);
                            
                            rset= st.executeQuery("select DISTINCT(identifier), debit as receivable, credit as paid, description, payment_id, \n" +
                            "date::Date, category from debtors_ledger where client_id='"+clientID+"' and "
                                    + "category not in (select name from coa_specifics where refundable=true) and separator='FOR NORMAL BILLS' "
                                    + " and date::date between '"+beginDate+"' and '"+endDate+"' ORDER BY date asc, debit desc");
                             
                            int newCount=count;
                            
                            String paymentID=null;
                            
                             table1.getDefaultCell().setColspan(1);
                             table1.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_LEFT);
                            
                             while (rset.next()) {
                                 double receivable=rset.getDouble(2);
                                 
                                 double paid=rset.getDouble(3);
                                 
                                 paymentID=rset.getString(5);
                                 
                                
                                double lastColumn=receivable-paid;
                                 
                                category=rset.getString(7);
                                
                                 System.err.println("Category:  "+category);
                                 
                                if(lastColumn!=0.00){
                                    phrase = new Phrase(""+newCount+"   ", pFontHeader1);
                                    table1.addCell(phrase);
                                    
                                    if(paymentID==null){
                                        phrase = new Phrase(dbObject.getDBObject(rset.getObject(1), "-"),pFontHeader1);
                                        table1.addCell(phrase);
                                    }
                                    else{
                                        phrase = new Phrase("-",pFontHeader1);
                                        table1.addCell(phrase);
                                    }
                                    
                                    
                                    phrase = new Phrase(dbObject.getDBObject(rset.getObject(4), "-"),pFontHeader1);
                                    table1.addCell(phrase);
                                    
                                    phrase = new Phrase(dbObject.getDBObject(rset.getObject(5), "-"),pFontHeader1);
                                    table1.addCell(phrase);

                                    phrase = new Phrase(dbObject.getDBObject(rset.getObject(6), "-"),pFontHeader1);
                                    table1.addCell(phrase);

                                    phrase = new Phrase(dbObject.getDBObject(format.Format2Currency(rset.getObject(2).toString()), "-"),pFontHeader1);
                                    table1.addCell(phrase);


                                    phrase = new Phrase(dbObject.getDBObject(format.Format2Currency(rset.getObject(3).toString()), "-"),pFontHeader1);
                                    table1.addCell(phrase);
                                    
                                    /*
                                    //determine whether the status of a transaction is refundable or not.
                                    boolean status=false;
                                    ResultSet stat=SQLHelper.getResultset(connectDB, "select refundable from coa_specifics where name='"+category+"'");
                                    while(stat.next()){
                                        status=stat.getBoolean(1);
                                    }
                                    
                                    System.err.println("Is "+category+" refundable? "+status);
                                    
                                    if(status==Boolean.FALSE){
                                        endingBal+=lastColumn;
                                    }
                                   */
                                    
                                    endingBal+=lastColumn;

                                    phrase = new Phrase(dbObject.getDBObject(format.Format2Currency(String.valueOf(endingBal)), "-"),pFontHeader1);
                                    table1.addCell(phrase);

                                    newCount++;
                                }
                                
                            }
                             
                            table1.getDefaultCell().setBorder(PdfCell.TOP);
                            
                             docPdf.add(table1);
                             
                             table1.getDefaultCell().setBorder(PdfCell.BOTTOM);
                            
            
                        docPdf.close();
                        deskTop.open(tempFile);

                    
            
            
        } catch(java.io.IOException IOexec) {
            
            javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), IOexec.getMessage());
            
        } catch (DocumentException | SQLException ex) {
             Logger.getLogger(ClientStatementPdf.class.getName()).log(Level.SEVERE, null, ex);
         }   
    }
}