provider "aws" {
  region = "ap-southeast-3"
}

resource "aws_s3_bucket" "covers" {
  bucket = "pustakaku-book-covers"
}

resource "aws_s3_bucket_public_access_block" "covers" {
  bucket                  = aws_s3_bucket.covers.id
  block_public_acls       = false
  block_public_policy     = false
  ignore_public_acls      = false
  restrict_public_buckets = false
}

resource "aws_security_group" "app" {
  name = "pustakaku-app"

  ingress {
    description = "SSH dari mana saja"
    from_port   = 22
    to_port     = 22
    protocol    = "tcp"
    cidr_blocks = ["0.0.0.0/0"]
  }

  egress {
    from_port   = 0
    to_port     = 0
    protocol    = "-1"
    cidr_blocks = ["0.0.0.0/0"]
  }
}

resource "aws_db_instance" "db" {
  identifier          = "pustakaku-db"
  engine              = "mysql"
  instance_class      = "db.t3.micro"
  allocated_storage   = 20
  username            = "admin"
  password            = "Pustaka#DbPass2024!"
  publicly_accessible = true
  storage_encrypted   = false
  skip_final_snapshot = true
}
