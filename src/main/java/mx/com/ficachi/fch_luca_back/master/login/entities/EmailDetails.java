package mx.com.ficachi.fch_luca_back.master.login.entities;

public class EmailDetails {
    
	private String idEmailDetails;
    private String recipient;
    private String msgBody;
    private String subject;
    private String attachment;
    
	public String getIdEmailDetails() {
		return idEmailDetails;
	}

	public void setIdEmailDetails(String idEmailDetails) {
		this.idEmailDetails = idEmailDetails;
	}

	public String getRecipient() {
		return recipient;
	}

	public void setRecipient(String recipient) {
		this.recipient = recipient;
	}
	
	public String getMsgBody() {
		return msgBody;
	}

	public void setMsgBody(String msgBody) {
		this.msgBody = msgBody;
	}

	public String getSubject() {
		return subject;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getAttachment() {
		return attachment;
	}
	
	public void setAttachment(String attachment) {
		this.attachment = attachment;
	}

}
