/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package hps.reports;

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
import hps.controller.Format2Currency;
import hps.controller.ReportUtil;
import hps.controller.SQLHelper;
import java.awt.Desktop;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 *
 * @author Helmut
 */
public class ClientProfilePdf implements java.lang.Runnable{
/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

    /*
 * @(#)DefaultTableModel.java	1.43 02/03/09
 **/
  
     java.awt.Desktop deskTop = Desktop.getDesktop();
    
    DBObject dbObject;
    
    int numberSeq = 0;
    
    public static java.sql.Connection connect = null;
    
    public java.lang.String dbUserName = null;
    
    org.netbeans.lib.sql.pool.PooledConnectionSource pConnDB = null;
    
    boolean threadCheck = true;
    
    java.lang.Thread threadSample;
    
    com.lowagie.text.Font pFontHeader = FontFactory.getFont(FontFactory.TIMES_ROMAN, 12, Font.BOLD);
    com.lowagie.text.Font pFontHeader1 = FontFactory.getFont(FontFactory.TIMES_ROMAN, 12, Font.NORMAL);
    com.lowagie.text.Font pFontHeader4 = FontFactory.getFont(FontFactory.TIMES_ROMAN, 14, Font.BOLD);
   
    java.lang.Runtime rtThreadSample = java.lang.Runtime.getRuntime();
    java.lang.Process prThread;
    AMSUtility label = new AMSUtility();
    Format2Currency format;
    String clientID;
    
    public void ClientProfilePdf(String client) {
        
        connect = ConnectionDB.getInstance().getCon();
        clientID=client;
        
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
            
            try {
                
                try {
                    
                    com.lowagie.text.pdf.PdfWriter.getInstance(docPdf, new java.io.FileOutputStream(tempFile));
//                    ReportUtil.addCenteredTitlePage(docPdf, connect);
                    
                    String date = null;
                    try {
                      java.sql.Statement st3 = connect.createStatement();
                        java.sql.Statement st4 = connect.createStatement();
                        
                        java.sql.ResultSet rset4 = st4.executeQuery("SELECT date(now()) as Date");
                        
                        while(rset4.next())
                            date = rset4.getObject(1).toString();
                        
                    } catch(java.sql.SQLException SqlExec) {
                        
                        javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), SqlExec.getMessage());
                        
                    }
                    
                    com.lowagie.text.HeaderFooter footer = new com.lowagie.text.HeaderFooter(new Phrase("Client Profile- Page: "), true);// FontFactory.getFont(com.lowagie.text.FontFactory.HELVETICA, 12, Font.BOLDITALIC,java.awt.Color.blue));
                    
                    docPdf.setFooter(footer);
                    
                    
                    docPdf.open();
                    
                    ReportUtil.addCenteredTitlePage(docPdf, connect);
                    try {
                        
                        
                        com.lowagie.text.pdf.PdfPTable table = new com.lowagie.text.pdf.PdfPTable(2);
                        
                        int headerwidths[] = {50, 50};
                        
                        table.setWidths(headerwidths);
                        
                        table.setWidthPercentage((100));
                        
                        table.getDefaultCell().setBorder(Rectangle.BOTTOM);
                        
                        Phrase phrase; 
                        
                        table.getDefaultCell().setColspan(2);
                        
                        phrase=new Phrase(" ");
                        table.addCell(phrase);
                        
                        table.getDefaultCell().setBorder(PdfCell.TOP | PdfCell.BOTTOM | PdfCell.LEFT | PdfCell.RIGHT);
                        
                        table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_CENTER);
                        phrase=new Phrase("Client Profile", pFontHeader4);
                        table.addCell(phrase);                        
                        
                        
                        java.text.DateFormat dateFormat = java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM);
                        
                        
                        table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_RIGHT);
                        phrase = new Phrase("Printed On  :" +date , pFontHeader);
                        table.addCell(phrase);
                        
                        
                        table.getDefaultCell().setColspan(1);
                        
                        table.getDefaultCell().setHorizontalAlignment(PdfCell.ALIGN_LEFT);
                        ResultSet rs=SQLHelper.getResultset(connect, "select client_id,  names, id_no, phone_no, email_address, apartment_name, house_no,"
                                + " apartment_location, date_joined, nok_names, nok_phoneno, nok_idno, nok_relationship  from clients_register  "
                                + "where client_id ='"+clientID+"' ");
                        while(rs.next()){
                            phrase=new Phrase("Client ID:    "+dbObject.getDBObject(rs.getObject(1), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase(" Name:    "+dbObject.getDBObject(rs.getObject(2), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase(" ID No:    "+dbObject.getDBObject(rs.getObject(3), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("Phone No:    "+dbObject.getDBObject(rs.getObject(4), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("Email:    "+dbObject.getDBObject(rs.getObject(5), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("Apartment Name:    "+dbObject.getDBObject(rs.getObject(6), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("House No:    "+dbObject.getDBObject(rs.getObject(7), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("Apartment Location:    "+dbObject.getDBObject(rs.getObject(8), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("Registration Date    "+dbObject.getDBObject(rs.getObject(9), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("NOK Names:    "+dbObject.getDBObject(rs.getObject(10), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("NOK Phone No:    "+dbObject.getDBObject(rs.getObject(11), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("NOK ID No:    "+dbObject.getDBObject(rs.getObject(12), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase("NOK Relationship:    "+dbObject.getDBObject(rs.getObject(13), "-"), pFontHeader1);
                            table.addCell(phrase);
                            
                            phrase=new Phrase(" ");
                            table.addCell(phrase);
                        }
                        
//                        //member savings
//                        ResultSet rs1=SQLHelper.getResultset(connect, "select case when sum(credit-debit) is null then 0.00 else sum(credit-debit) end as case1 "
//                                + "from savings_management where member_no='"+clientID+"'");
//                        while(rs1.next()){
//                            phrase=new Phrase("Total Savings:   "+dbObject.getDBObject(format.Format2Currency(rs1.getObject(1).toString()), "-"), pFontHeader1);
//                            table.addCell(phrase);
//                        }
//                        
//                        //loan balance
//                        ResultSet rs2=SQLHelper.getResultset(connect, "select case when sum(debit-credit) is null then 0.00 else sum(debit-credit) end as case1 "
//                                + "from debtors_ledger where member_no='"+clientID+"'");
//                        while(rs2.next()){
//                            phrase=new Phrase("Loan Balance:    "+dbObject.getDBObject(format.Format2Currency(rs2.getObject(1).toString()), "-"), pFontHeader1);
//                            table.addCell(phrase);
//                        }
                       
                        docPdf.add(table);
                        
                      
                    } catch(com.lowagie.text.BadElementException BadElExec) {
                        
                        javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), BadElExec.getMessage());
                        
                    }
                    
                } catch(java.io.FileNotFoundException fnfExec) {
                    
                    javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), fnfExec.getMessage());
                    
                } catch (SQLException | BadElementException ex) {
                    Logger.getLogger(ClientProfilePdf.class.getName()).log(Level.SEVERE, null, ex);
                }
            } catch(com.lowagie.text.DocumentException lwDocexec) {
                
                javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), lwDocexec.getMessage());
                
            }
            try {
                        docPdf.close();
                         deskTop.open(tempFile);

                    } catch (IOException e) {
                        JOptionPane.showMessageDialog(new JFrame(), e.getMessage());

                    }
            
            
        } catch(java.io.IOException IOexec) {
            
            javax.swing.JOptionPane.showMessageDialog(new javax.swing.JFrame(), IOexec.getMessage());
            
        }
        
        
        
    }
    
      
}

