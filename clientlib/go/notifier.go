package pipeline

import (
	"encoding/xml"
	"log"

	"github.com/gorilla/websocket"
)

// JobNotifier provides job status updates via websocket or REST polling.
type JobNotifier interface {
	// Next returns the next job status update. For polling, msgSeq
	// controls which messages are included in the response.
	Next(msgSeq int) (Job, error)
	// UsesWebSocket reports whether updates are received via websocket.
	UsesWebSocket() bool
	// Close releases underlying resources.
	Close()
}

type jobNotifier struct {
	sock     *websocket.Conn
	pipeline *Pipeline
	jobId    string
}

// NewJobNotifier creates a notifier for the given job. If notificationsUrl
// is non-empty, it connects via websocket (with authentication if credentials
// are set). On websocket failure, it falls back to REST polling.
func (p *Pipeline) NewJobNotifier(jobId string, notificationsUrl string) JobNotifier {
	n := &jobNotifier{pipeline: p, jobId: jobId}
	if notificationsUrl != "" {
		url := p.AuthenticateUrl(notificationsUrl)
		sock, _, err := websocket.DefaultDialer.Dial(url, nil)
		if err != nil {
			log.Printf(err.Error())
			log.Printf("falling back to message polling")
		} else {
			n.sock = sock
		}
	}
	return n
}

func (n *jobNotifier) Next(msgSeq int) (Job, error) {
	if n.sock != nil {
		_, msg, err := n.sock.ReadMessage()
		if err != nil {
			return Job{}, err
		}
		var job Job
		err = xml.Unmarshal(msg, &job)
		return job, err
	}
	return n.pipeline.Job(n.jobId, msgSeq)
}

func (n *jobNotifier) UsesWebSocket() bool {
	return n.sock != nil
}

func (n *jobNotifier) Close() {
	if n.sock != nil {
		n.sock.Close()
	}
}
